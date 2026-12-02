package com.hiltonroscoe.gufo.rfc3629utf8;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the Event-B source. The test generates the Rodin save.
 * {@link EventBText} reads that save, rejects a formula outside the fragment,
 * and checks the coverage-row guards and actions. The walks check the two
 * laws: an ill-formed sequence is never the sequence an accept event requires,
 * and a determined U+FEFF reading is zero-width.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String CLOSURE = "https://hiltonroscoe.com/ns/gufo/utf8#well-formedness";
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");

    @Test
    void reasonedModulesDoNotNameTheEventBVocabulary() throws Exception {
        for (String file : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/well-formedness.ttl",
                "ontology/well-formedness-abox.ttl",
                "ontology/well-formedness-shapes.ttl",
                "ontology/references.ttl",
                "ontology/clauses.ttl",
                "ontology/coverage.ttl",
                "cq/foundational-cq.ttl",
                "cq/well-formedness-cq.ttl")) {
            String text = Files.readString(ROOT.resolve(file), StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file);
            assertFalse(text.contains("eventb/"), file);
        }
    }

    @Test
    void registriesDoNotImportTheClosure() throws Exception {
        try (var paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(text.contains("owl:imports <" + VOCABULARY + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + CLOSURE + ">"), file.toString());
                assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/utf8#>"), file.toString());
                Matcher rationales = RATIONALE.matcher(text);
                assertTrue(rationales.find(), file.toString());
                rationales.reset();
                while (rationales.find()) {
                    assertTrue(rationales.group(1).startsWith("event: "), file + " " + rationales.group(1));
                }
            }
        }
    }

    @Test
    void bitFormulasAreRejectedByTheFragment() {
        var plus = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parsePredicate("n=n+1"));
        assertTrue(plus.getMessage().contains("not Event-B text"), plus.getMessage());
        var division = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment("filled \u2254 c\u00F764"));
        assertTrue(division.getMessage().contains("not Event-B text"), division.getMessage());
    }

    @Test
    void acceptanceRowsMatchTheRodinText() throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb/invalid-sequence"));
        String registry = Files.readString(
                ROOT.resolve("eventb/invalid-sequence-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(project, registry, "utf8:EventB-");
        for (String id : List.of(
                "utf8:EventB-octet-sequence",
                "utf8:EventB-well-formed",
                "utf8:EventB-acceptance-phase",
                "utf8:EventB-accept",
                "utf8:EventB-accept-flag",
                "utf8:EventB-accept-glue",
                "utf8:EventB-took-character")) {
            assertTrue(ids.contains(id), id);
        }

        Map<String, ElementSpec> concrete = components(project.resolve("SequenceAcceptance_flag.bum"));
        assertEquals("phase=accepted\u21D4tookCharacter=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=pending", "seq\u2208OctetSequence", "seq\u2208wellFormed"),
                concrete.get("accept").guards);
        State start = apply(new State("pending", false), concrete.get("INITIALISATION").actions);
        assertEquals(new State("pending", false), start);
        assertTrue(enabled(concrete.get("accept"), start));
        State accepted = apply(start, concrete.get("accept").actions);
        assertEquals(new State("accepted", true), accepted);
        assertFalse(enabled(concrete.get("accept"), accepted));
        assertTrue(accepted.phase.equals("accepted") == accepted.flag);
    }

    @Test
    void feoffRowsMatchTheRodinText() throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb/feoff-reading"));
        String registry = Files.readString(
                ROOT.resolve("eventb/feoff-reading-coverage.ttl"), StandardCharsets.UTF_8);
        Set<String> ids = EventBText.check(project, registry, "utf8:EventB-");
        for (String id : List.of(
                "utf8:EventB-reading",
                "utf8:EventB-position",
                "utf8:EventB-interpret",
                "utf8:EventB-interpret-later",
                "utf8:EventB-interpret-forbidden",
                "utf8:EventB-feoff-glue",
                "utf8:EventB-as-zero-width")) {
            assertTrue(ids.contains(id), id);
        }

        Map<String, ElementSpec> concrete = components(project.resolve("FeoffReading_cases.bum"));
        assertEquals("reading=zeroWidth\u21D4asZeroWidth=TRUE", concrete.get("glue").predicate);
        assertEquals("interpret", concrete.get("interpret_later").refines);
        assertEquals("interpret", concrete.get("interpret_forbidden").refines);
        State start = apply(new State("unread", false), concrete.get("INITIALISATION").actions);
        Set<State> seen = new LinkedHashSet<>();
        ArrayDeque<State> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (!seen.add(state)) {
                continue;
            }
            assertTrue(state.phase.equals("zeroWidth") == state.flag, state.toString());
            for (String event : List.of("interpret_later", "interpret_forbidden")) {
                if (enabled(concrete.get(event), state)) {
                    pending.add(apply(state, concrete.get(event).actions));
                }
            }
        }
        assertEquals(Set.of(new State("unread", false), new State("zeroWidth", true)), seen);
        String actions = Files.readString(project.resolve("FeoffReading_cases.bum"), StandardCharsets.UTF_8);
        assertFalse(actions.contains("reading \u2254 signature"));
    }

    private static boolean enabled(ElementSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.startsWith("reading=")) {
                if (!state.phase.equals(guard.substring("reading=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208") || guard.endsWith("=TRUE") || guard.endsWith("=later")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions) {
        State current = state;
        for (String action : actions) {
            if (action.startsWith("phase \u2254 ")) {
                current = new State(action.substring("phase \u2254 ".length()), current.flag);
            } else if (action.startsWith("reading \u2254 ")) {
                current = new State(action.substring("reading \u2254 ".length()), current.flag);
            } else if (action.equals("tookCharacter \u2254 FALSE") || action.equals("asZeroWidth \u2254 FALSE")) {
                current = new State(current.phase, false);
            } else if (action.equals("tookCharacter \u2254 TRUE") || action.equals("asZeroWidth \u2254 TRUE")) {
                current = new State(current.phase, true);
            } else {
                throw new AssertionError("unparsed action " + action);
            }
        }
        return current;
    }

    private static Map<String, ElementSpec> components(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, ElementSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, ElementSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")
                && element.getTagName().endsWith(".invariant")) {
            specs.put(name, new ElementSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static ElementSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new ElementSpec("", guards, actions, refines);
    }

    private record State(String phase, boolean flag) {
    }

    private record ElementSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}

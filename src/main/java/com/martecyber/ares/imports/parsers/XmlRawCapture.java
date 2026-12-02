package com.martecyber.ares.imports.parsers;

import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.util.*;

/**
 * Turns one XML element, with everything inside it, into plain maps/lists/strings for a
 * detection's raw data — nothing flattened or dropped: repeated children become lists, nesting is
 * kept, and attributes are keys alongside the children ({@code "@name"} only if a child has the
 * same name). An element holding only text becomes that string; text next to attributes or
 * children is kept under {@code "#text"}.
 *
 * <p>Fits a streaming parser: create it on the element's START_ELEMENT, then pass it every
 * following event until {@link #isComplete()}.
 */
public final class XmlRawCapture {

    private static final class Node {
        final String name;
        final Map<String, String> attributes = new LinkedHashMap<>();
        final Map<String, Object> children = new LinkedHashMap<>();
        final StringBuilder text = new StringBuilder();

        Node(XMLStreamReader r) {
            name = r.getLocalName();
            for (int i = 0; i < r.getAttributeCount(); i++) {
                attributes.put(r.getAttributeLocalName(i), r.getAttributeValue(i));
            }
        }

        @SuppressWarnings("unchecked")
        void add(String child, Object value) {
            Object previous = children.get(child);
            if (previous == null) {
                children.put(child, value);
            } else if (previous instanceof List<?> list) {
                ((List<Object>) list).add(value);
            } else {
                children.put(child, new ArrayList<>(List.of(previous, value)));
            }
        }

        Object value() {
            String content = text.toString().trim();
            if (attributes.isEmpty() && children.isEmpty()) return content;
            Map<String, Object> map = new LinkedHashMap<>();
            attributes.forEach((k, v) -> map.put(children.containsKey(k) ? "@" + k : k, v));
            map.putAll(children);
            if (!content.isEmpty()) map.put("#text", content);
            return map;
        }
    }

    private final Deque<Node> open = new ArrayDeque<>();
    private final Set<String> excluded;
    private int skipping;
    private Object result;

    /** @param excluded names of descendant elements to leave out, at any depth */
    public XmlRawCapture(XMLStreamReader atStartElement, String... excluded) {
        this.excluded = Set.of(excluded);
        open.push(new Node(atStartElement));
    }

    public void accept(XMLStreamReader r, int event) {
        if (isComplete()) return;
        if (event == XMLStreamConstants.START_ELEMENT) {
            if (skipping > 0 || excluded.contains(r.getLocalName())) skipping++;
            else open.push(new Node(r));
        } else if (event == XMLStreamConstants.CHARACTERS || event == XMLStreamConstants.CDATA) {
            if (skipping == 0) open.peek().text.append(r.getText());
        } else if (event == XMLStreamConstants.END_ELEMENT) {
            if (skipping > 0) {
                skipping--;
                return;
            }
            Node closed = open.pop();
            if (open.isEmpty()) result = closed.value();
            else open.peek().add(closed.name, closed.value());
        }
    }

    public boolean isComplete() {
        return result != null;
    }

    /** The captured element; while it is still open, what has been read of it so far. */
    public Object value() {
        return result != null ? result : open.peekLast().value();
    }

    /** Reads the whole element the reader is positioned on, leaving it on its END_ELEMENT. */
    public static Object read(XMLStreamReader r, String... excluded) throws XMLStreamException {
        XmlRawCapture capture = new XmlRawCapture(r, excluded);
        while (!capture.isComplete() && r.hasNext()) capture.accept(r, r.next());
        return capture.value();
    }
}

package com.gempukku.swccgo.freetable;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Something on the free table: a card, a pile of cards or a counter. Its id says nothing about its cards, and a card gets a
 * new one whenever it comes out of a pile or a hand.
 */
final class FreeThing {
    /** The piles that a player of the card game has, which stay where they are when they are empty. */
    static final String RESERVE = "reserve", FORCE = "force", USED = "used", LOST = "lost", OUTSIDE = "outside";

    /**
     * @param number the card itself, for as long as it is at the table. No client ever hears it.
     * @param owner  the seat that brought it
     * @param up     its front is seen
     * @param other  a card with two fronts shows the second one
     */
    record Card(int number, String blueprint, int owner, boolean up, boolean other) {
        Card up(boolean now) {
            return new Card(number, blueprint, owner, now, now && other);
        }

        Card turned() {
            return new Card(number, blueprint, owner, true, !other);
        }

        JSONArray save() {
            JSONArray row = new JSONArray();
            row.add(number);
            row.add(blueprint);
            row.add(owner);
            row.add((up ? 1 : 0) + (other ? 2 : 0));
            return row;
        }

        static Card load(JSONArray row) {
            int sides = row.getIntValue(3);
            return new Card(row.getIntValue(0), row.getString(1), row.getIntValue(2), (sides & 1) > 0, (sides & 2) > 0);
        }
    }

    final String id;
    double x, z;
    /** Degrees, counter-clockwise seen from above; 0 is upright for the seats at the near side. */
    int turn;
    long layer;
    /** The seat that may always move it, or -1 for everybody's. */
    int owner = -1;
    /** One of the piles above, "counter", or null. */
    String kind;
    String name;
    /** The thing it is attached to: it goes where that one goes. */
    String on;
    /** A number on the card, or of the counter. */
    Integer mark;
    /** The destiny it was drawn for. */
    String destiny;
    /** From the bottom to the top. */
    List<Card> cards = new ArrayList<>();
    /** When it last changed, as the clients count it. */
    long version;
    /** A stamp of each change; an undo brings the old one back. */
    long stamp;

    // only while somebody holds it; not kept
    int holder = -1;
    long heldAt;
    double liveX, liveZ;
    long liveVersion;

    FreeThing(String id) {
        this.id = id;
    }

    FreeThing copy() {
        FreeThing copy = new FreeThing(id);
        copy.x = x;
        copy.z = z;
        copy.turn = turn;
        copy.layer = layer;
        copy.owner = owner;
        copy.kind = kind;
        copy.name = name;
        copy.on = on;
        copy.mark = mark;
        copy.destiny = destiny;
        copy.cards = new ArrayList<>(cards);
        copy.version = version;
        copy.stamp = stamp;
        copy.holder = holder;
        copy.heldAt = heldAt;
        copy.liveX = liveX;
        copy.liveZ = liveZ;
        copy.liveVersion = liveVersion;
        return copy;
    }

    Card top() {
        return cards.isEmpty() ? null : cards.get(cards.size() - 1);
    }

    /** It stays when its last card is taken. */
    boolean hasPlace() {
        return kind != null;
    }

    boolean isCounter() {
        return "counter".equals(kind);
    }

    /** One card that lies by itself. */
    boolean isCard() {
        return kind == null && cards.size() == 1;
    }

    boolean isPile() {
        return !isCounter() && !isCard();
    }

    JSONObject save() {
        JSONObject json = new JSONObject(true);
        json.put("i", id);
        json.put("x", x);
        json.put("z", z);
        json.put("r", turn);
        json.put("l", layer);
        json.put("o", owner);
        json.put("kind", kind);
        json.put("name", name);
        json.put("on", on);
        json.put("mark", mark);
        json.put("dy", destiny);
        json.put("v", version);
        JSONArray all = new JSONArray();
        cards.forEach(card -> all.add(card.save()));
        json.put("cards", all);
        return json;
    }

    static FreeThing load(JSONObject json) {
        FreeThing thing = new FreeThing(json.getString("i"));
        thing.x = json.getDoubleValue("x");
        thing.z = json.getDoubleValue("z");
        thing.turn = json.getIntValue("r");
        thing.layer = json.getLongValue("l");
        thing.owner = json.getIntValue("o");
        thing.kind = json.getString("kind");
        thing.name = json.getString("name");
        thing.on = json.getString("on");
        thing.mark = json.getInteger("mark");
        thing.destiny = json.getString("dy");
        thing.version = json.getLongValue("v");
        for (Object card : json.getJSONArray("cards"))
            thing.cards.add(Card.load((JSONArray) card));
        return thing;
    }
}

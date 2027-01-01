package com.gempukku.swccgo.ai.sabacc;

import com.alibaba.fastjson.JSON;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.hall.SabaccTestTables;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * resources/sabacc/card-values.json says what each card of the four house decks counts at a full table (#91), which has no
 * card game behind it. Here it is compared with what the rules of the card game say of the same cards.
 * With -Dsabacc.values.write=true the file is written anew.
 */
public class SabaccCardValuesTests {
    private static final Path FILE = Path.of("src", "main", "resources", "sabacc", "card-values.json");

    @Test
    public void theValuesAreThoseOfTheCardGame() throws Exception {
        Map<String, Object> file = new LinkedHashMap<>();
        for (String dealer : List.of("rkik", "doallyn", "hollis", "lando-light")) {
            SwccgGame game = SabaccTestTables.forTwo(dealer);
            SabaccVariant variant = game.getSabaccTable().getVariant();
            Map<String, Object> cards = new TreeMap<>();
            for (String player : List.of("Host", "Guest")) {
                SabaccHand hand = SabaccHand.read(game, player, variant, true, game.getGameState().getReserveDeck(player));
                for (int i = 0; i < hand.slots.size(); i++) {
                    SabaccHand.Slot slot = hand.slots.get(i);
                    Map<String, Object> card = new LinkedHashMap<>();
                    card.put("title", slot.card.getBlueprint().getTitle());
                    card.put("kind", hand.kindOf(i));
                    if (slot.kind == SabaccHand.Kind.FIXED || slot.kind == SabaccHand.Kind.OPTIONAL_WILD)
                        card.put("value", slot.value);
                    cards.put(slot.card.getBlueprintId(true), card);
                }
            }
            file.put(dealer, cards);
        }
        if (Boolean.getBoolean("sabacc.values.write"))
            Files.writeString(FILE, JSON.toJSONString(file, true).replace("\t", "  ") + "\n", StandardCharsets.UTF_8);
        assertEquals(JSON.parseObject(JSON.toJSONString(file)), JSON.parseObject(Files.readString(FILE, StandardCharsets.UTF_8)));
    }
}

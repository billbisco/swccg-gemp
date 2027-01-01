package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Starkiller Base: Forest */
public class Card_208_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rey", "214_22"); // Rey, All Of The Jedi
                    put("jedisaber", "211_33"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("card", "208_53"); // Starkiller Base: Forest
                    put("kylo", "204_43"); // Kylo Ren
                    put("saber", "204_58"); // Kylo Ren's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StarkillerBaseForestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Starkiller Base: Forest", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
    }

    @Test
    public void StarkillerBaseForestAddsTwoToPowerOfKyloAndReyWhileArmedWithLightsaberHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("kylo"), scn.GetLSCard("rey"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("kylo")));
        assertEquals(6, scn.GetPower(scn.GetLSCard("rey")));
        scn.AttachCardsTo(scn.GetDSCard("kylo"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("rey"), scn.GetLSCard("jedisaber"));
        assertEquals(7, scn.GetPower(scn.GetDSCard("kylo")));
        assertEquals(8, scn.GetPower(scn.GetLSCard("rey")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("kylo"), scn.GetLSCard("rey"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("kylo")));
        assertEquals(6, scn.GetPower(scn.GetLSCard("rey")));
    }
}

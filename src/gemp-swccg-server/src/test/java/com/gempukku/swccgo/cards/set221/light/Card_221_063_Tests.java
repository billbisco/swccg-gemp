package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_221_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_63");
                    put("clone", "210_9");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("dooku", "200_76");
                    put("tk", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GeonosisBadlandsOfNGziStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Geonosis: Badlands Of N'g'zi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.CLONE_ARMY);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GeonosisBadlandsOfNGziAddsOneToPowerOfCloneArmyAndSeparatistCharacters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("clone"), scn.GetDSCard("dooku"), scn.GetLSCard("rebel"), scn.GetDSCard("tk"));
        int clone = scn.GetPower(scn.GetLSCard("clone"));
        int dooku = scn.GetPower(scn.GetDSCard("dooku"));
        int rebel = scn.GetPower(scn.GetLSCard("rebel"));
        int tk = scn.GetPower(scn.GetDSCard("tk"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("clone"), scn.GetDSCard("dooku"), scn.GetLSCard("rebel"), scn.GetDSCard("tk"));
        assertEquals(clone + 1, scn.GetPower(scn.GetLSCard("clone")));
        assertEquals(dooku + 1, scn.GetPower(scn.GetDSCard("dooku")));
        assertEquals(rebel, scn.GetPower(scn.GetLSCard("rebel")));
        assertEquals(tk, scn.GetPower(scn.GetDSCard("tk")));
    }
}

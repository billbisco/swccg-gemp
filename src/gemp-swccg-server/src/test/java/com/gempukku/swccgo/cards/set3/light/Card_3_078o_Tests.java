package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_078o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cannon", "3_78o");
                    put("generator", "3_8");
                    put("trench", "3_62");
                    put("xwing", "1_146");
                    put("warrior", "1_28");
                }},
                new HashMap<>() {{
                    put("hoth", "3_143");
                    put("star", "1_302");
                    put("ion", "1_318");
                    put("vader", "1_168");
                    put("saber", "1_324");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void PlanetDefenderIonCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cannon").getBlueprint();

        assertEquals("Planet Defender Ion Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ION_CANNON);
        }});
    }

    /** During a battle at Hoth the cannon targets a Star Destroyer (armor 6) with an Ion Cannon and Vader's Lightsaber. */
    private VirtualTableScenario Fire(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("star"), scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetDSCard("star"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("star"), scn.GetDSCard("ion"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("generator"), scn.GetLSCard("warrior"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("cannon"));
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("hoth"));
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("star"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void PlanetDefenderIonCannonPrintedMakesAllWeaponsAboardLostAndResetsPowerAndHyperspeed() {
        var scn = Fire(4);
        scn.LSChooseCard(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("saber")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("ion")));
        assertEquals(0, scn.GetPower(scn.GetDSCard("star")));
        assertEquals(0, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetDSCard("star")), scn.epsilon);
    }

    @Test
    public void PlanetDefenderIonCannonPrintedDoesNothingWhenTotalEqualsArmor() {
        var scn = Fire(3);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("star"), scn.GetDSCard("ion")));
        assertEquals(8, scn.GetPower(scn.GetDSCard("star")));
    }
}

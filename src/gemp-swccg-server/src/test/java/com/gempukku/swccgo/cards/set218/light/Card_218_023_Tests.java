package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Liswarr */
public class Card_218_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "218_23");
                    put("homestead", "216_46");
                    put("kachirho", "215_14");
                    put("kashyyyk", "2_64");
                    put("yavin", "1_135");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LiswarrStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Liswarr", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AUZITUCK_GUNSHIP);
        }});
    }

    @Test
    public void LiswarrDeploysForOneLessAndIsStrongerWhileWookieeHomesteadOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        assertEquals(5, scn.GetDeployCost(scn.GetLSCard("card")));
        scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("homestead"));
        assertEquals(5 - 1, scn.GetDeployCost(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("yavin")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    /** Light Side's total power in a battle at Kachirho with a lone Rebel Trooper. */
    private int GetPowerAtKachirho(boolean withHomestead, boolean atKashyyyk) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        if (withHomestead)
            scn.AttachCardsTo(scn.GetLSCard("kachirho"), scn.GetLSCard("homestead"));
        scn.MoveCardsToLocation(atKashyyyk ? scn.GetLSCard("kashyyyk") : scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetLSCard("kachirho"));
        return scn.GetLSTotalPower();
    }

    @Test
    public void LiswarrAddsTwoToTotalPowerAtKashyyykSitesOnlyIfAtKashyyykWithHomestead() {
        int without = GetPowerAtKachirho(false, true);
        assertEquals(without + 2, GetPowerAtKachirho(true, true));
        assertEquals(without, GetPowerAtKachirho(true, false));
    }
}

package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("swilla", "1_30");
                    put("bothan", "6_10");
                    put("corridor", "5_82");
                }},
                new HashMap<>() {{
                    put("card", "4_107");
                    put("trooper", "1_194");
                    put("greedo", "2_89");
                    put("saber4", "9_165");
                    put("kessel", "1_288");
                }},
                60, 60,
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
    public void ZuckussStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Zuckuss", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.SCOUT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ZUCKUSS);
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void ZuckussAddsTwoToPowerOfAnythingHePilotsAndImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var kessel = scn.GetDSCard("kessel");
        var saber4 = scn.GetDSCard("saber4");
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, saber4);
        scn.BoardAsPilot(saber4, card);
        assertEquals(5, scn.GetPower(saber4));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
    }

    @Test
    public void ZuckussMovesForFreeAsAReact() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(lsite, rebel, trooper);
        scn.MoveCardsToLocation(corridor, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(lsite);
        scn.DSUseCardAction(card);
        scn.DSChooseCard(lsite);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(card));
    }

    private void battleWithAliens(VirtualTableScenario scn) {
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetDSCard("card");
        var greedo = scn.GetDSCard("greedo");
        var bothan = scn.GetLSCard("bothan");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card, greedo, bothan, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsite);
    }

    @Test
    public void ZuckussMakesOneAlienOfAbilityLessThanThreeForfeitZeroOncePerBattleForOneForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var bothan = scn.GetLSCard("bothan");
        var greedo = scn.GetDSCard("greedo");
        var rebel = scn.GetLSCard("rebel");

        battleWithAliens(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "forfeit");
        assertTrue(scn.DSHasCardChoicesAvailable(bothan, greedo));
        assertFalse(scn.DSHasCardChoiceAvailable(rebel));
        assertFalse(scn.DSHasCardChoiceAvailable(card));
        scn.DSChooseCard(bothan);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(bothan));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(card));
    }
}

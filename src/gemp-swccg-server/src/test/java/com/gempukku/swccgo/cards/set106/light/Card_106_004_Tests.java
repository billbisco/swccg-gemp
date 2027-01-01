package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Gold Squadron Y-wing */
public class Card_106_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("goldSquadronYwing", "106_4");
                    put("yavin", "1_135"); // Yavin 4
                    put("kessel", "1_126"); // Kessel
                    put("dutch", "1_8"); // Dutch
                    put("gold1", "1_141"); // Gold 1
                    put("ion", "2_81"); // SW4 Ion Cannon
                    put("other", "1_147"); // Y-wing
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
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
    public void GoldSquadronYwingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("goldSquadronYwing").getBlueprint();
        
        assertEquals("Gold Squadron Y-wing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.OTSD, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(ModelType.Y_WING, card.getModelTypes().iterator().next());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    @Test
    public void GoldSquadronYwingPermanentPilotProvidesAbilityOfTwoAndAddsTwoToPower() {
        var scn = GetScenario();
        var goldSquadronYwing = scn.GetLSCard("goldSquadronYwing");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, goldSquadronYwing);
        assertEquals(2, scn.GetLSAbilityAtLocation(kessel));
        assertEquals(2 + 2, scn.GetPower(goldSquadronYwing));
    }

    @Test
    public void GoldSquadronYwingDeploysMinusTwoAtYavinFour() {
        var scn = GetScenario();
        //test1: 2 Force at Yavin 4 but not at Kessel
        var goldSquadronYwing = scn.GetLSCard("goldSquadronYwing");
        var yavin = scn.GetLSCard("yavin");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(goldSquadronYwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(goldSquadronYwing);
        assertTrue(scn.LSHasCardChoiceAvailable(yavin)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(kessel));
        scn.LSChooseCard(yavin);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void GoldSquadronYwingDeploysMinusTwoToSameLocationAsDutch() {
        var scn = GetScenario();
        var goldSquadronYwing = scn.GetLSCard("goldSquadronYwing");
        var kessel = scn.GetLSCard("kessel");
        var dutch = scn.GetLSCard("dutch");
        var gold1 = scn.GetLSCard("gold1");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, gold1);
        scn.BoardAsPilot(gold1, dutch);
        scn.MoveCardsToLSHand(goldSquadronYwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(goldSquadronYwing);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, goldSquadronYwing);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    /** The Y-wing fires an SW-4 Ion Cannon at a TIE Fighter (maneuver 3) with a destiny of 3; returns whether the TIE is ionized. */
    private boolean IonizesTIE(String shooter) {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var ion = scn.GetLSCard("ion");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard(shooter), tie);
        scn.AttachCardsTo(scn.GetLSCard(shooter), ion);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(ion);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        return scn.GetManeuver(tie) == 0;
    }

    @Test
    public void GoldSquadronYwingAddsOneToItsIonCannonWeaponDestinyDraws() {
        var scn = GetScenario();
        assertTrue(IonizesTIE("goldSquadronYwing"));
        assertFalse(IonizesTIE("other"));
    }
}

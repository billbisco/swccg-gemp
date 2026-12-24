package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vees", "9_22");
                    put("lando", "5_5");
                    put("marmor", "9_10");
                    put("mace", "1_19");
                    put("trooper", "1_28");
                    put("bay", "12_86");
                    put("bwing", "9_64");
                    put("torpedoes", "1_158");
                    put("xwing", "1_146");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void LieutenantSTooVeesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("vees").getBlueprint();

        assertEquals("Lieutenant s'Too Vees", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }

    private int DestinyDrawsToTotalPower(VirtualTableScenario scn, PhysicalCardImpl companion) {
        var vees = scn.GetLSCard("vees");
        var mace = scn.GetLSCard("mace");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vees, companion, mace, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false);
    }

    private void PutAtDockingBay(VirtualTableScenario scn) {
        var vees = scn.GetLSCard("vees");
        var bay = scn.GetLSCard("bay");
        var bwing = scn.GetLSCard("bwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var xwing = scn.GetLSCard("xwing");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, vees, bwing);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.MoveCardsToBottomOfLSReserveDeck(torpedoes, blaster);
        scn.LSActivateForceCheat(3);
    }

    @Test
    public void LieutenantSTooVeesAddsOneDestinyToTotalPowerWhenInBattleWithLando() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");

        assertEquals(1, DestinyDrawsToTotalPower(scn, lando));
    }

    @Test
    public void LieutenantSTooVeesAddsOneDestinyToTotalPowerWhenInBattleWithMarmor() {
        var scn = GetScenario();
        var marmor = scn.GetLSCard("marmor");

        assertEquals(1, DestinyDrawsToTotalPower(scn, marmor));
    }

    @Test
    public void LieutenantSTooVeesAddsNothingWhenInBattleWithOthers() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");

        assertEquals(0, DestinyDrawsToTotalPower(scn, trooper));
    }

    @Test
    public void LieutenantSTooVeesDeploysStarshipWeaponFromReserveDeckOnYourStarfighterPresentOnceDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: not in the control phase
        //test2: only the starship weapon; only on the starfighter present
        //test3: once
        var vees = scn.GetLSCard("vees");
        var bwing = scn.GetLSCard("bwing");
        var torpedoes = scn.GetLSCard("torpedoes");

        PutAtDockingBay(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(vees)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(vees, "Deploy card from Reserve Deck");
        assertEquals(1, scn.LSGetSelectableCount()); //test2
        scn.LSChooseCard(torpedoes);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bwing, torpedoes));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vees)); //test3
    }

    @Test
    public void LieutenantSTooVeesCannotDeployStarshipWeaponWithoutYourStarfighterPresent() {
        var scn = GetScenario();
        var vees = scn.GetLSCard("vees");
        var bwing = scn.GetLSCard("bwing");

        PutAtDockingBay(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vees));
    }

    @Test
    public void LieutenantSTooVeesCannotDeployStarshipWeaponAwayFromDockingBay() {
        var scn = GetScenario();
        var vees = scn.GetLSCard("vees");
        var bwing = scn.GetLSCard("bwing");

        PutAtDockingBay(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vees, bwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(vees));
    }
}

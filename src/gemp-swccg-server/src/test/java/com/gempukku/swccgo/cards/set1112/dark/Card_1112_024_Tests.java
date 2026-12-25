package com.gempukku.swccgo.cards.set1112.dark;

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

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1112_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "1_21"); put("jedi2", "12_10");
                    put("chamber", "12_076");
                }},
                new HashMap<>() {{
                    put("aurra", "1112_24");
                    put("rifle", "13_53");
                }},
                10, 10,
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
    public void AurraSingMayRelocateToAJedisSiteDuringOpponentsActivate() {
        var scn = GetScenario();
        var aurra = scn.GetDSCard("aurra");
        var blueprint = aurra.getBlueprint();
        var jedi = scn.GetLSCard("jedi");
        var chamber = scn.GetLSCard("chamber");
        var site = scn.GetDSStartingLocation();

        assertEquals("Aurra Sing", blueprint.getTitle());
        assertTrue(blueprint.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(Side.DARK, blueprint.getSide());
        assertEquals(1, blueprint.getDestiny(), scn.epsilon);
        assertEquals(4, blueprint.getDeployCost(), scn.epsilon);
        assertEquals(4, blueprint.getPower(), scn.epsilon);
        assertEquals(4, blueprint.getAbility(), scn.epsilon);
        assertEquals(3, blueprint.getForfeit(), scn.epsilon);
        assertTrue(blueprint.hasPersona(Persona.AURRA));
        scn.BlueprintCardTypeCheck(blueprint, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(blueprint, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintIconCheck(blueprint, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, blueprint.getExpansionSet());
        assertEquals(Rarity.V, blueprint.getRarity());

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, jedi);
        scn.MoveCardsToLocation(site, aurra);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        scn.LSPass();
        if (scn.LSDecisionAvailable("You have not activated Force")) {
            scn.LSChooseYes();
        }
        assertTrue(scn.DSCardActionAvailable(aurra, "Relocate to a Jedi's site"));
        scn.DSUseCardAction(aurra, "Relocate to a Jedi's site");
        assertTrue(scn.DSHasCardChoiceAvailable(chamber));
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertEquals(chamber, aurra.getAtLocation());
    }

    @Test
    public void AurraSingRelocatesOnlyOnceEachActivatePhase() {
        var scn = GetScenario();
        var aurra = scn.GetDSCard("aurra");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("jedi"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.LSActivateForceCheat(1);
        scn.LSPass();
        if (scn.LSDecisionAvailable("You have not activated Force")) scn.LSChooseYes();
        scn.DSUseCardAction(aurra, "Relocate to a Jedi's site");
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, aurra);
        scn.LSPass();
        scn.LSChooseYes();
        assertEquals(Phase.ACTIVATE, scn.GetCurrentPhase());
        assertFalse(scn.DSCardActionAvailable(aurra, "Relocate to a Jedi's site"));
    }

    private VirtualTableScenario AurraWithHerRifleAndAJedi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetLSCard("jedi"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("rifle"));
        return scn;
    }

    @Test
    public void AurraSingFiresHerWeaponAtAJediOncePerGameDuringYourMovePhaseAndAHitJediIsLost() {
        //test1: offered during your move phase, and the hit Jedi is lost
        //test2: not a second time in the game
        var scn = AurraWithHerRifleAndAJedi();
        var aurra = scn.GetDSCard("aurra");
        var jedi = scn.GetLSCard("jedi");
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(aurra, "Fire weapon at a Jedi")); //test1
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(aurra, "Fire weapon at a Jedi");
        if (scn.DSHasCardChoiceAvailable(jedi)) {
            scn.DSChooseCard(jedi);
        }
        scn.PassAllResponses();
        assertEquals(com.gempukku.swccgo.common.Zone.TOP_OF_LOST_PILE, jedi.getZone()); //test1

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jedi);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(aurra, "Fire weapon at a Jedi")); //test2
    }

    @Test
    public void AurraSingCannotFireAtAJediElsewhereOrWithoutAWeapon() {
        var scn = AurraWithHerRifleAndAJedi();
        var aurra = scn.GetDSCard("aurra");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(aurra, "Fire weapon"));

        scn = GetScenario();
        aurra = scn.GetDSCard("aurra");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra, scn.GetLSCard("jedi"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(aurra, "Fire weapon"));
    }

    @Test
    public void AurraSingDoesNotMakeAJediLostThatSheHitsInABattle() {
        var scn = AurraWithHerRifleAndAJedi();
        var aurra = scn.GetDSCard("aurra");
        var jedi = scn.GetLSCard("jedi");
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        if (scn.DSHasCardChoiceAvailable(jedi)) {
            scn.DSChooseCard(jedi);
        }
        for (int i = 0; i < 20 && !jedi.isHit(); ++i) {
            if (scn.DSAnyDecisionsAvailable()) scn.DSPass(); else scn.LSPass();
        }
        assertTrue(jedi.isHit());
        for (int i = 0; i < 6 && !scn.AwaitingLSWeaponsSegmentActions(); ++i) {
            if (scn.DSAnyDecisionsAvailable()) {
                assertFalse(scn.DSCardActionAvailable(aurra, "Lost hit Jedi"));
                scn.DSPass();
            }
            else {
                scn.LSPass();
            }
        }
        assertEquals(scn.GetDSStartingLocation(), jedi.getAtLocation());
    }
}

package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blasted Varmints */
public class Card_4_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_46"); // Blasted Varmints
                    put("xwing", "1_146"); // X-wing
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("snake", "4_113"); // Vine Snake
                    put("snake2", "4_113"); // Vine Snake
                    put("snake3", "4_113"); // Vine Snake
                    put("mynock", "4_110"); // Mynock
                    put("mynock2", "4_110"); // Mynock
                    put("boba", "105_4"); // Boba Fett
                    put("rancor", "6_139"); // Rancor
                    put("desert", "6_169"); // Tatooine: Desert
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlastedVarmintsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blasted Varmints", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Leia has two Vine Snakes on her and Boba Fett one, at a planet site; your X-wing has two Mynocks on it. */
    private VirtualTableScenario GetParasitesAttached() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("boba"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetDSCard("snake"), scn.GetDSCard("snake2"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("snake3"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetDSCard("mynock"), scn.GetDSCard("mynock2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    private int DetachFrom(VirtualTableScenario scn, PhysicalCardImpl host, PhysicalCardImpl firstDetached) {
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Detach");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetDSCard("boba"), scn.GetLSCard("xwing")));
        scn.LSChooseCard(host);
        scn.PassAllResponses();
        scn.LSChooseCard(firstDetached);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BlastedVarmintsDetachesAllVineSnakesFromOneCharacterForOneForce() {
        var scn = GetParasitesAttached();
        assertEquals(1, DetachFrom(scn, scn.GetLSCard("leia"), scn.GetDSCard("snake")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("snake"), scn.GetDSCard("snake2"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), scn.GetDSCard("snake3")));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetDSCard("mynock")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void BlastedVarmintsDetachesAllMynocksFromOneStarfighterForOneForce() {
        var scn = GetParasitesAttached();
        assertEquals(1, DetachFrom(scn, scn.GetLSCard("xwing"), scn.GetDSCard("mynock")));
        assertAtLocation(scn.GetLSCard("yavin"), scn.GetDSCard("mynock"), scn.GetDSCard("mynock2"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetDSCard("snake")));
    }

    @Test
    public void BlastedVarmintsRequiresOneForceToDetachButNotToLoseMynock() {
        var scn = GetParasitesAttached();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertEquals(0, scn.GetLSForcePileCount());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Detach"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Mynock"));
    }

    @Test
    public void BlastedVarmintsCausesOneMynockAttachedToStarfighterToBeLostForFree() {
        var scn = GetParasitesAttached();
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Mynock");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("snake")));
        scn.LSChooseCard(scn.GetDSCard("mynock"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("mynock"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetDSCard("mynock2")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void BlastedVarmintsMakesCreatureSelectItsTargetAgain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetDSCard("rancor"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "attack");
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassCardPlayResponses();
        scn.PassResponses("PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        scn.DSExpectDecision("ATTACK_TARGET_SELECTED");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}

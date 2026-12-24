package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rendezvous", "5_66");
                    put("lando", "5_5");
                    put("miner", "5_8");
                    put("luke", "1_19");
                    put("chamber", "6_81");
                    put("desert", "6_85");
                }},
                new HashMap<>() {{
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
    public void RendezvousPointOnTatooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rendezvous").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RendezvousPointOnTatooineMovesCloudCityCharacterToJabbasPalaceSiteForFreeWithoutPresence() {
        var scn = GetScenario();
        //test1: only the character with the icon and ability > 1 may be chosen
        //test2: he moves without presence there and without using Force
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var miner = scn.GetLSCard("miner");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, lando, miner, luke);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(rendezvous, "Jabba's Palace site");
        assertTrue(scn.LSHasCardChoicesNotAvailable(miner, luke)); //test1
        scn.LSChooseCard(lando);
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, lando); //test2
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, rendezvous);
    }

    @Test
    public void RendezvousPointOnTatooineMovesCharacterToOtherJabbasPalaceIconLocationWithPresenceForOneForce() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var desert = scn.GetLSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLocation(desert, luke);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(rendezvous);
        scn.LSChooseCard(lando);
        scn.LSChooseCard(desert);
        scn.PassAllResponses();
        assertAtLocation(desert, lando);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void RendezvousPointOnTatooineCannotMoveToOtherJabbasPalaceIconLocationWithoutPresence() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var desert = scn.GetLSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(rendezvous));
    }

    @Test
    public void RendezvousPointOnTatooineCannotMoveToOtherJabbasPalaceIconLocationWithoutForce() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var desert = scn.GetLSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLocation(desert, luke);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToLSTurn();
        scn.LSActivateMaxForceAndPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertTrue(scn.LSCardPlayAvailable(rendezvous));
        scn.DrainLSForcePileTo(0);
        scn.LSPass();
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(rendezvous));
    }

    @Test
    public void RendezvousPointOnTatooineCannotMoveToLocationWithoutTheIcon() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(rendezvous));
    }

    @Test
    public void RendezvousPointOnTatooineIsPlayableOnlyInYourControlPhase() {
        var scn = GetScenario();
        //test1: not in the opponent's control phase
        //test2: in your control phase
        //test3: not in your deploy phase
        var rendezvous = scn.GetLSCard("rendezvous");
        var lando = scn.GetLSCard("lando");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLSHand(rendezvous);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(rendezvous)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(rendezvous)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(rendezvous)); //test3
    }
}

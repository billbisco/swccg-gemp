package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Losing Track */
public class Card_11_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_37"); // Losing Track
                    put("arena", "11_44"); // Podrace Arena
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("anakin", "11_47"); // Anakins Podracer
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("dud", "11_96"); // Dud Bolt's Podracer
                    put("trooper", "1_194"); // Stormtrooper
                    put("lost", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LosingTrackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Losing Track", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LosingTrackUsedPlacesTopCardOfOpponentsLostPileOnTheirReserveDeckDuringBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("lost"), scn.GetTopOfDSReserveDeck());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    private VirtualTableScenario GetRace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), scn.GetLSCard("anakin"), scn.GetDSCard("dud"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetLSCard("race"), "Initiate a Podrace");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LosingTrackLostDamagesPodracerOnlyIfDestinyIsMoreThanItsDestinyNumber() {
        var scn = GetRace();
        scn.PrepareLSDestiny(4);
        scn.LSPlayCard(scn.GetLSCard("card"), "damaged");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("anakin"), scn.GetDSCard("dud")));
        scn.LSChooseCard(scn.GetDSCard("dud"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("dud").isDamaged());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        scn = GetRace();
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("card"), "damaged");
        scn.LSChooseCard(scn.GetDSCard("dud"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("dud").isDamaged());
    }

    @Test
    public void LosingTrackLostUsesOneForceToRepairYourPodracer() {
        var scn = GetRace();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Repair"));
        scn.LSPass();
        scn.GetLSCard("anakin").setDamaged(true);
        scn.GetDSCard("dud").setDamaged(true);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Repair");
        scn.LSChooseCard(scn.GetLSCard("anakin"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("anakin").isDamaged());
        assertTrue(scn.GetDSCard("dud").isDamaged());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}

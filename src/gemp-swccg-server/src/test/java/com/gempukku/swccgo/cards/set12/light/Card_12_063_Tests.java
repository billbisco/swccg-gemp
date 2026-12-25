package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bodyguard", "12_63");
                    put("amidala", "14_25");
                    put("sabe", "12_25");
                    put("luke", "1_19");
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
    public void MyLoyalBodyguardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bodyguard").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MyLoyalBodyguardDeploysHandmaidenToAmidalasLocationFromReserveDeck() {
        var scn = GetScenario();
        //test1: only a handmaiden may be chosen
        //test2: at Amidala's location, for her normal cost of 2
        var bodyguard = scn.GetLSCard("bodyguard");
        var amidala = scn.GetLSCard("amidala");
        var sabe = scn.GetLSCard("sabe");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(bodyguard);
        scn.MoveCardsToLocation(site, amidala);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(sabe, luke);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(bodyguard);
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(sabe);
        scn.PassAllResponses();
        assertAtLocation(site, sabe); //test2
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, bodyguard);
    }

    @Test
    public void MyLoyalBodyguardCannotDeployHandmaidenWithoutAmidalaOnTable() {
        var scn = GetScenario();
        var bodyguard = scn.GetLSCard("bodyguard");
        scn.StartGame();
        scn.MoveCardsToLSHand(bodyguard);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(bodyguard));
    }

    @Test
    public void MyLoyalBodyguardCannotDeployHandmaidenOutsideYourDeployPhase() {
        var scn = GetScenario();
        var bodyguard = scn.GetLSCard("bodyguard");
        var amidala = scn.GetLSCard("amidala");
        scn.StartGame();
        scn.MoveCardsToLSHand(bodyguard);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), amidala);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(bodyguard));
    }

    /** Dark Side battles Light Side's cards at the Marketplace; Light Side holds the Interrupt. */
    private void DSBattles(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var bodyguard = scn.GetLSCard("bodyguard");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(bodyguard);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLocation(site, cards);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
    }

    private void BodyguardIsNeverOffered(VirtualTableScenario scn) {
        var bodyguard = scn.GetLSCard("bodyguard");
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(bodyguard));
            return scn.AwaitingDSWeaponsSegmentActions();
        });
    }

    @Test
    public void MyLoyalBodyguardAddsOneBattleDestinyIfOpponentInitiatedBattleWhereYourHandmaidenAndAmidalaAre() {
        var scn = GetScenario();
        //test1: one from ability, one added
        var bodyguard = scn.GetLSCard("bodyguard");
        var amidala = scn.GetLSCard("amidala");
        var sabe = scn.GetLSCard("sabe");
        scn.StartGame();
        DSBattles(scn, amidala, sabe);
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(bodyguard));
        scn.LSPlayCard(bodyguard, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount()); //test1
        assertInZone(Zone.USED_PILE, bodyguard);
    }

    @Test
    public void MyLoyalBodyguardAddsNoBattleDestinyWithoutHandmaiden() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        DSBattles(scn, amidala, luke);
        BodyguardIsNeverOffered(scn);
    }

    @Test
    public void MyLoyalBodyguardAddsNoBattleDestinyWithoutAmidala() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");
        var sabe = scn.GetLSCard("sabe");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), amidala);
        DSBattles(scn, sabe, luke);
        BodyguardIsNeverOffered(scn);
    }

    @Test
    public void MyLoyalBodyguardAddsNoBattleDestinyWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var bodyguard = scn.GetLSCard("bodyguard");
        var amidala = scn.GetLSCard("amidala");
        var sabe = scn.GetLSCard("sabe");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(bodyguard);
        scn.MoveCardsToLocation(site, vader, amidala, sabe);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.LSDecisionAvailable("responses") && scn.LSCardPlayAvailable(bodyguard));
            return scn.AwaitingLSWeaponsSegmentActions();
        });
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}

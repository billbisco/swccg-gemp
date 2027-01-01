package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Actions that deploy a card the player can see (stacked, or in own hand) or look at a hand are offered only if that can
 * happen: otherwise the player would pay Force, lose the Interrupt or use up a limited action for nothing. Each test shows
 * the action is absent, and that it is there as soon as the missing condition is met.
 */
public class OfferedActionsTests {
    private static VirtualTableScenario scenario(HashMap<String, String> ls, HashMap<String, String> ds) {
        if (ls.isEmpty())
            ls.put("rebel", "1_28");
        if (ds.isEmpty())
            ds.put("trooper", "1_194");
        var scn = new VirtualTableScenario(ls, ds, 20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    private static HashMap<String, String> cards(String... namesAndIds) {
        var cards = new HashMap<String, String>();
        for (int i = 0; i < namesAndIds.length; i += 2)
            cards.put(namesAndIds[i], namesAndIds[i + 1]);
        return cards;
    }

    /** Whether the player's current decision offers an action of the card with the text. */
    private static boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        assertTrue(player + " must be the one to act", decision != null && decision.getText().contains("action or Pass"));
        String[] cardIds = decision.getDecisionParameters().get("cardId");
        String[] texts = decision.getDecisionParameters().get("actionText");
        for (int i = 0; cardIds != null && i < cardIds.length; i++)
            if (cardIds[i].equals(String.valueOf(card.getCardId())) && texts[i].contains(text))
                return true;
        return false;
    }

    /** The same player's next chance to act, so that the actions are worked out anew. */
    private static void bothPass(VirtualTableScenario scn, String player, Phase phase) {
        if (player.equals(scn.LS))
            scn.SkipToLSTurn(phase);
        else
            scn.SkipToDSTurn(phase);
    }

    @Test
    public void TauntaunBonesOffersNoStackedCardWithoutAPlaceToDeployItTo() {
        var scn = scenario(cards("bones", "1104_19", "tauntaun", "3_70", "starting", "13_5", "ridge", "3_62"), cards());
        var bones = scn.GetLSCard("bones");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"), bones);
        scn.StackCardsOn(scn.GetLSCard("starting"), scn.GetLSCard("tauntaun"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(offered(scn, scn.LS, bones, "Deploy card from under Starting Effect"));

        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        bothPass(scn, scn.LS, Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, bones, "Deploy card from under Starting Effect"));
    }

    @Test
    public void LevitationAttackIsNotPlayedWithoutACharacterForTheDevice() {
        var scn = scenario(cards(), cards("levitation", "1106_43", "starting", "13_69", "belt", "1_207", "trooper", "1_194"));
        var levitation = scn.GetDSCard("levitation");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"));
        scn.StackCardsOn(scn.GetDSCard("starting"), scn.GetDSCard("belt"));
        scn.MoveCardsToDSHand(levitation);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(offered(scn, scn.DS, levitation, "Deploy devices"));

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(offered(scn, scn.DS, levitation, "Deploy devices"));
    }

    @Test
    public void HarvestIsNotPlayedWithoutACharacterForTheDevice() {
        var scn = scenario(cards("harvest", "1115_11", "starting", "13_5", "belt", "1_40", "rebel", "1_28"), cards());
        var harvest = scn.GetLSCard("harvest");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
        scn.StackCardsOn(scn.GetLSCard("starting"), scn.GetLSCard("belt"));
        scn.MoveCardsToLSHand(harvest);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(offered(scn, scn.LS, harvest, "Deploy a device"));

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, harvest, "Deploy a device"));
    }

    @Test
    public void AdvancedPreparationDeploysTheTrenchBeforeAttackRunAndIsNotPlayedWithoutTheDeathStar() {
        var scn = scenario(cards("prep", "1103_2", "starting", "13_5", "run", "2_42", "trench", "2_62"), cards("deathstar", "2_143"));
        var prep = scn.GetLSCard("prep");
        var run = scn.GetLSCard("run");
        var trench = scn.GetLSCard("trench");
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
        scn.StackCardsOn(scn.GetLSCard("starting"), run, trench);
        scn.MoveCardsToLSHand(prep);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(offered(scn, scn.LS, prep, "Deploy cards from under Starting Effect"));

        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, prep, "Deploy cards from under Starting Effect"));
        scn.LSPlayCard(prep, "Deploy cards from under Starting Effect");
        for (int i = 0; i < 20 && !run.getZone().isInPlay(); i++) {
            if (scn.LSGetDecision() != null && scn.LSHasCardChoiceAvailable(trench))
                scn.LSChooseCard(trench);
            else if (scn.LSGetDecision() != null && scn.LSHasCardChoiceAvailable(run))
                scn.LSChooseCard(run);
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(trench.getZone().isInPlay());
        assertEquals(trench, run.getAttachedTo());
    }

    @Test
    public void YodaOffersNoJediTestThatCannotDeploy() {
        var scn = scenario(cards("yoda", "1220_107", "strong", "1261_87", "test", "4_77", "jungle", "4_86", "luke", "1_19"), cards());
        var yoda = scn.GetLSCard("yoda");
        assertEquals("Strong Is Vader", scn.GetLSCard("strong").getTitle());
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strong"));
        scn.StackCardsOn(scn.GetLSCard("strong"), scn.GetLSCard("test"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoda); // no mentor on Dagobah
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(offered(scn, scn.LS, yoda, "Deploy a Jedi Test"));

        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), yoda, scn.GetLSCard("luke"));
        bothPass(scn, scn.LS, Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, yoda, "Deploy a Jedi Test"));
    }

    @Test
    public void ThereIsNoTryOffersNoStackedCardThatCostsMoreForceThanAvailable() {
        for (String id : new String[]{"1112_42", "1240_36"}) {
            var scn = scenario(cards(), cards("try", id, "room", "1240_51", "blown", "1240_21", "vader", "1_168"));
            var effect = scn.GetDSCard("try");
            scn.MoveLocationToTable(scn.GetDSCard("room"));
            scn.AttachCardsTo(scn.GetDSCard("room"), effect);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("blown"));
            scn.StackCardsOn(scn.GetDSCard("blown"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(3);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, offered(scn, scn.DS, effect, "Deploy a card stacked"));

            scn.DSPass();
            scn.EnsureDSForcePile(6);
            scn.LSPass();
            scn.EnsureDSForcePile(6);
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(id, offered(scn, scn.DS, effect, "Deploy a card stacked"));
        }
    }

    @Test
    public void AngerFearAggressionOffersNoShieldThatIsAlreadyOnTable() {
        var scn = scenario(cards("card", "1115_1", "shield", "13_1", "same", "13_1", "other", "13_3"), cards());
        var card = scn.GetLSCard("card");
        scn.MoveCardsToLSSideOfTable(card, scn.GetLSCard("same"));
        scn.StackCardsOn(card, scn.GetLSCard("shield"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(offered(scn, scn.LS, card, "Play a Defensive Shield"));

        scn.StackCardsOn(card, scn.GetLSCard("other"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, card, "Play a Defensive Shield"));
        scn.LSUseCardAction(card, "Play a Defensive Shield");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("shield")));
    }

    @Test
    public void ScannerTechsAndHyperwaveScanOfferNoLookAtAnEmptyHand() {
        for (String id : new String[]{"1210_138", "1103_20"}) {
            var scn = scenario(cards("scanner", id), cards("trooper", "1_194"));
            var scanner = scn.GetLSCard("scanner");
            scn.MoveCardsToLSSideOfTable(scanner);
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            for (var card : new java.util.ArrayList<>(scn.gameState().getHand(scn.DS)))
                scn.MoveCardsToTopOfDSReserveDeck((PhysicalCardImpl) card);
            scn.SkipToPhase(Phase.MOVE);
            scn.DSPass();
            assertFalse(id, offered(scn, scn.LS, scanner, "Peek at opponent's hand"));
        }
        for (String id : new String[]{"1210_37", "1103_34"}) {
            var scn = scenario(cards("rebel", "1_28"), cards("scan", id));
            var scan = scn.GetDSCard("scan");
            scn.MoveCardsToDSSideOfTable(scan);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(3);
            scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
            scn.SkipToPhase(Phase.MOVE);
            scn.LSPass();
            assertTrue(id, offered(scn, scn.DS, scan, "Peek at opponent's hand"));
        }
    }

    @Test
    public void ThiefDevicesAndEffectsOfferNoTheftOfYourOwnCards() {
        String[][] cases = {{"2_36", "Steal device"}, {"4_15", "Steal weapon or device"}};
        for (String[] each : cases) {
            var scn = scenario(cards("thief", each[0], "droid", "2_15", "luke", "1_19", "mine", "1_40"),
                    cards("trooper", "1_194", "comlink", "1_201"));
            var thief = scn.GetLSCard("thief");
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("droid"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("droid"), thief);
            thief.setPlayCardOptionId(com.gempukku.swccgo.common.PlayCardOptionId.PLAY_CARD_OPTION_1);
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("mine"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(1);
            assertFalse(each[0], offered(scn, scn.LS, thief, each[1]));

            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("comlink"));
            scn.LSPass();
            scn.DSPass();
            scn.SkipToLSTurn(Phase.CONTROL);
            assertTrue(each[0], offered(scn, scn.LS, thief, each[1]));
        }
    }

    @Test
    public void KaminoOffersNoSiteWithoutTheForceItUses() {
        var scn = scenario(cards("kamino", "211_43"), cards());
        var kamino = scn.GetLSCard("kamino");
        scn.MoveLocationToTable(kamino);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(offered(scn, scn.LS, kamino, "Deploy a Kamino site"));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(offered(scn, scn.LS, kamino, "Deploy a Kamino site"));
    }
}

package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Salt Consumption (salt-consumption), People, 3 points, Dark Side.
 * Catalog wording: "You have 3 or more cards stacked under your Hem Dazon at once."
 * <p>
 * Hem Dazon (2_90): "Once during each of your deploy phases, may place, face down, one card from hand or Force Pile
 * under Hem, as 'salt consumption.' ... Power = 1 + number of cards underneath." Dark deploys Hem to its Tatooine:
 * Marketplace, then stacks one card under him in each of its deploy phases. A card from the Force Pile reports no
 * result of its own; that route is seen when the deploy phase ends.
 */
public class Achievement_salt_consumption_Tests {
    private static final String ID = "salt-consumption";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of(), Map.of("hem", "2_90"));
    }

    @Test
    public void SaltConsumptionCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Salt Consumption", row.name());
        assertEquals("You have 3 or more cards stacked under your Hem Dazon at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark deploys Hem Dazon to the Marketplace in its next deploy phase; Light passes, and Dark acts again. */
    private static PhysicalCardImpl deployHem(VirtualTableScenario scn) {
        var hem = scn.GetDSCard("hem");
        B26Table.darkDeploys(scn, hem, scn.GetDSStartingLocation(), 4);
        // Light may act in Dark's deploy phase too; it passes.
        scn.LSPass();
        return hem;
    }

    /** In the current deploy phase Dark stacks {@code card} from hand under Hem (hand and Force Pile both hold cards). */
    private static void stackFromHand(VirtualTableScenario scn, PhysicalCardImpl hem, PhysicalCardImpl card) {
        scn.DSUseCardAction(hem);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
    }

    @Test
    public void ThreeCardsFromHandInThreeDeployPhasesEarnItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var hem = deployHem(scn);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));

        stackFromHand(scn, hem, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        stackFromHand(scn, hem, scn.GetDSFiller(2));
        assertEquals(2, scn.GetStackedCards(hem).size());
        awards.AssertNobodyEarned(ID);
        scn.SkipToDSTurn(Phase.DEPLOY);
        stackFromHand(scn, hem, scn.GetDSFiller(3));

        // 3 cards underneath: power 1 + 3 = 4.
        assertEquals(3, scn.GetStackedCards(hem).size());
        assertEquals(4, scn.GetPower(hem), scn.epsilon);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void TheThirdCardFromTheForcePileEarnsItWhenTheDeployPhaseEnds() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var hem = deployHem(scn);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2));

        stackFromHand(scn, hem, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        stackFromHand(scn, hem, scn.GetDSFiller(2));
        scn.SkipToDSTurn(Phase.DEPLOY);
        // Dark's hand is empty: Hem takes the top card of the Force Pile without a choice.
        assertEquals(0, scn.GetDSHandCount());
        scn.EnsureDSForcePile(2);
        scn.DSUseCardAction(hem);
        scn.PassAllResponses();
        assertEquals(3, scn.GetStackedCards(hem).size());
        awards.AssertNobodyEarned(ID);

        scn.SkipToPhase(Phase.BATTLE);
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoCardsUnderHemDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var hem = deployHem(scn);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2));

        stackFromHand(scn, hem, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        stackFromHand(scn, hem, scn.GetDSFiller(2));
        scn.SkipToDSTurn(Phase.BATTLE);

        assertEquals(2, scn.GetStackedCards(hem).size());
        awards.AssertNobodyEarned(ID);
    }
}

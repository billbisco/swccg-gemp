package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Seeking An Audience (V): original text (2018). */
public class Card_201_009_TextStates_Tests {
    @Test
    public void SeekingAnAudienceOriginalText() {
        info("201_9o", "Printed", LocalDate.of(2018, 7, 8),
                "If a Jabba's Palace site on table, deploy on table. His Name Is Anakin is canceled. Once per turn, if Han frozen, may use 2 Force to [download] a non-[Reflections III]: C-3PO, Chewie, Lando, Leia, or R2-D2. Once per game, may place this Effect out of play to retrieve an alien or [Independent] starship into hand. [Immune to Alter.]");
    }

    @Test
    public void SeekingAnAudienceDeploysWithAJabbasPalaceSiteAndCancelsHisNameIsAnakin() {
        for (String id : new String[]{"201_9o", "201_9"}) {
            var scn = scenario("L:seeking=" + id, "L:audience=6_81", "D:anakin=11_70");
            var seeking = scn.GetLSCard("seeking");
            scn.StartGame();
            scn.MoveCardsToLSHand(seeking);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertFalse(id, scn.LSDeployAvailable(seeking));
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.MoveLocationToTable(scn.GetLSCard("audience"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("anakin"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(id, id.endsWith("o"), scn.LSDeployAvailable(seeking));
            if (id.endsWith("o")) {
                scn.LSDeployCard(seeking);
                settle(scn);
                assertEquals(Zone.SIDE_OF_TABLE, seeking.getZone());
                assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("anakin").getZone()));
                // No personal Force generation text
                assertFalse(offered(scn, scn.LS, seeking, "Deploy card"));
            }
        }
    }

    @Test
    public void SeekingAnAudienceDeploysChewieForTwoForceWhileHanFrozen() {
        var scn = scenario("L:seeking=201_9o", "L:audience=6_81", "L:han=1_11", "L:chewie=2_3", "D:chamber=5_166");
        var seeking = scn.GetLSCard("seeking");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(seeking, "Use 2 Force"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.FreezeCard(scn.GetLSCard("han"));
        toPhase(scn, scn.LS, Phase.DEPLOY, 8);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("chewie"));
        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardActionAvailable(seeking, "Use 2 Force"));
        scn.LSUseCardAction(seeking, "Use 2 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSStartingLocation());
        settle(scn);
        assertTrue(scn.CardsAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie")));
    }

    @Test
    public void SeekingAnAudiencePlacedOutOfPlayToRetrieveAnAlienIntoHand() {
        var scn = scenario("L:seeking=201_9o", "L:audience=6_81", "L:elom=6_12", "L:luke=1_19", "D:x=1_194");
        var seeking = scn.GetLSCard("seeking");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveCardsToLSSideOfTable(seeking);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("elom"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(seeking, "Place out of play");
        stepUntil(scn, () -> scn.LSGetDecision() != null && scn.LSHasCardChoiceAvailable(scn.GetLSCard("elom")) && !scn.LSGetDecision().getDecisionParameters().containsKey("actionId"));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("elom")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("elom"));
        settle(scn);
        assertEquals(Zone.HAND, scn.GetLSCard("elom").getZone());
        assertEquals(Zone.OUT_OF_PLAY, seeking.getZone());
    }
}

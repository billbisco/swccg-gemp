package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Asteroids Do Not Concern Me (V), printed text of the slip: battleground asteroid sectors; one card per deploy phase. */
public class Card_1105_001_TextStates_Tests {
    @Test
    public void AsteroidsDoNotConcernMePrintedTextCountsEveryBattlegroundAsteroidSectorYouControl() {
        for (boolean iconAdded : new boolean[]{false, true}) {
        for (String id : new String[]{"1105_1o", "1105_1"}) {
            var scn = scenario("L:asteroids=" + id, "L:hoth=3_55", "L:field=4_81", "L:bigone=4_82", "L:x1=1_146", "L:x2=1_146", "D:x=1_194");
            var asteroids = scn.GetLSCard("asteroids");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("hoth"));
            scn.MoveLocationToTable(scn.GetLSCard("field"));
            scn.MoveLocationToTable(scn.GetLSCard("bigone"));
            scn.MoveCardsToLSSideOfTable(asteroids);
            scn.MoveCardsToLocation(scn.GetLSCard("field"), scn.GetLSCard("x1"));
            scn.MoveCardsToLocation(scn.GetLSCard("bigone"), scn.GetLSCard("x2"));
            // Big One has no Dark Side Force icon of its own, so it is no battleground until it gains one
            if (iconAdded)
                scn.ApplyAdHocModifier(new IconModifier(asteroids, scn.GetLSCard("bigone"), Icon.DARK_FORCE));
            scn.SkipToLSTurn(Phase.CONTROL);
            int life = scn.GetDSLifeForceRemaining();
            int loss = iconAdded && id.endsWith("o") ? 2 : 1;
            scn.LSUseCardAction(asteroids, "Make opponent lose " + loss + " Force");
            again(scn, scn.LS);
            assertEquals(id, life - loss, scn.GetDSLifeForceRemaining());
        }
        }
    }

    @Test
    public void AsteroidsDoNotConcernMePrintedTextDeploysOneCardPerDeployPhase() {
        for (String id : new String[]{"1105_1o", "1105_1"}) {
            var scn = scenario("L:asteroids=" + id, "L:hoth=3_55", "L:field=4_81", "L:field2=4_81", "D:x=1_194");
            var asteroids = scn.GetLSCard("asteroids");
            var field = scn.GetLSCard("field");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("hoth"));
            scn.MoveCardsToLSSideOfTable(asteroids);
            toPhase(scn, scn.LS, Phase.DEPLOY, 3);
            scn.MoveCardsToTopOfLSReserveDeck(field);
            scn.LSUseCardAction(asteroids, "Deploy Rycar's Run or asteroid sector");
            stepUntil(scn, () -> selectable(scn, scn.LS, field));
            scn.LSChooseCard(field);
            again(scn, scn.LS);
            assertEquals(Zone.LOCATIONS, field.getZone());
            // both: an action with a time frame and one target may be used once in that time frame
            assertFalse(id, scn.LSCardActionAvailable(asteroids, "Deploy Rycar's Run or asteroid sector"));
        }
    }
}

package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;

/** R2-D2 (Artoo-Detoo) (V): the 2018, May 2020, October 2020 and November 2021 texts. */
public class Card_201_006_TextStates_Tests {
    @Test
    public void R2D2OlderTextsAndDeployCosts() {
        assertEquals(3, info("201_6o", "Printed", LocalDate.of(2018, 7, 8),
                "While present with a Scomp link, adds one [Light Side] icon here. While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. Immune to Fire Extinguisher.").getDeployCost(), 0.001);
        assertEquals(1, info("201_6o1", "PC-E1", LocalDate.of(2020, 3, 22),
                "While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While with a Scomp link, adds one [Light Side] icon here, and, once per game, if about to be lost, may place in Used Pile. Immune to Fire Extinguisher and Restraining Bolt.").getDeployCost(), 0.001);
        assertEquals(2, info("201_6o2", "PC-E2", LocalDate.of(2020, 10, 14),
                "While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While with a Scomp link, adds one [Light Side] icon here. Immune to Fire Extinguisher and Restraining Bolt.").getDeployCost(), 0.001);
        assertEquals(2, info("201_6o3", "PC-E4", LocalDate.of(2021, 11, 27),
                "While aboard a starfighter, adds 2 to power, maneuver, and hyperspeed. While present with a Scomp link, adds one [Light Side] icon here. Immune to Fire Extinguisher and Restraining Bolt.").getDeployCost(), 0.001);
    }

    @Test
    public void R2D2ImmunitiesByText() {
        for (String id : new String[]{"201_6o", "201_6o1", "201_6o2", "201_6o3", "201_6"}) {
            var scn = scenario("L:r2=" + id, "D:bolt=1_205");
            var r2 = scn.GetLSCard("r2");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
            scn.MoveCardsToDSHand(scn.GetDSCard("bolt"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            assertEquals(id, !id.equals("201_6"), immune(scn, r2, Title.Fire_Extinguisher));
            // Restraining Bolt may be deployed on him with the first and the current text only
            assertEquals(id, id.equals("201_6o") || id.equals("201_6"), scn.DSDeployAvailable(scn.GetDSCard("bolt")));
        }
    }

    @Test
    public void R2D2SubtractsFromDestinyWithTheCurrentTextOnly() {
        for (String id : new String[]{"201_6o", "201_6o1", "201_6o2", "201_6o3", "201_6"}) {
            var scn = scenario("L:r2=" + id, "L:luke=1_19", "D:vader=1_168");
            var r2 = scn.GetLSCard("r2");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            assertEquals(1, scn.GetIconCount(site, Icon.LIGHT_FORCE));
            scn.MoveCardsToLocation(site, r2, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            assertEquals(id, 2, scn.GetIconCount(site, Icon.LIGHT_FORCE));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.DSInitiateBattle(site);
            scn.SkipToPowerSegment();
            scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
            scn.DSChooseYes();
            boolean offered = false;
            for (int i = 0; i < 8 && !offered && !scn.LSDecisionAvailable("battle destiny?"); ++i) {
                offered = scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(r2, "Subtract 1");
                if (!offered)
                    scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(id, id.equals("201_6"), offered);
        }
    }

    @Test
    public void R2D2IsWithAScompLinkWhileEnclosedInAVehicle() {
        for (String id : new String[]{"201_6o", "201_6o1", "201_6o2", "201_6o3"}) {
            var scn = scenario("L:r2=" + id, "L:crawler=1_150", "D:bay=1_291");
            var bay = scn.GetDSCard("bay");
            scn.StartGame();
            scn.MoveLocationToTable(bay);
            int icons = scn.GetIconCount(bay, Icon.LIGHT_FORCE);
            scn.MoveCardsToLocation(bay, scn.GetLSCard("crawler"));
            scn.BoardAsPassenger(scn.GetLSCard("crawler"), scn.GetLSCard("r2"));
            boolean with = id.equals("201_6o1") || id.equals("201_6o2");
            assertEquals(id, icons + (with ? 1 : 0), scn.GetIconCount(bay, Icon.LIGHT_FORCE));
        }
    }

    @Test
    public void R2D2May2020TextGoesToUsedPileOncePerGameInsteadOfBeingLost() {
        for (String id : new String[]{"201_6o1", "201_6o2"}) {
            var scn = scenario("L:r2=" + id, "D:vader=1_168");
            var r2 = scn.GetLSCard("r2");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSExecuteAdHocEffect(r2, new LoseCardFromTableEffect(new TopLevelGameTextAction(r2, r2.getCardId()), r2));
            boolean may2020 = id.endsWith("o1");
            stepUntil(scn, () -> offered(scn, scn.LS, r2, "Place in Used Pile") || !r2.getZone().isInPlay());
            if (may2020)
                scn.LSUseCardAction(r2, "Place in Used Pile");
            settle(scn);
            assertEquals(id, may2020 ? Zone.USED_PILE : Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(r2.getZone()));
        }
    }
}

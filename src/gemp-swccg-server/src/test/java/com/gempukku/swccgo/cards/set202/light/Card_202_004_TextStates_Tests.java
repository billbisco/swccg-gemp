package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Yoda, Keeper Of The Peace: the 2018 and October 2019 printings. */
public class Card_202_004_TextStates_Tests {
    @Test
    public void YodaKeeperOfThePeaceOriginalText() {
        var original = info("202_4o", "Printed", LocalDate.of(2018, 7, 8),
                "Deploys -1 to Coruscant. May lose 1 Force to cancel Force Lightning targeting your character present. Neither player may draw more than one battle destiny here (those destiny draws may not be modified or canceled). Immune to attrition.");
        var october2019 = info("202_4o1", "PC-E1", LocalDate.of(2019, 10, 14),
                "Deploys -1 to Coruscant. May lose 1 Force to cancel Force Lightning targeting your character present. Neither player may draw more than one battle destiny here (those destiny draws may not be modified or canceled). Immune to attrition.");
        // The lore first says "Jedi Council member" on the 2019 image
        assertFalse(original.getLore().contains("Jedi Council member"));
        assertFalse(original.hasKeyword(Keyword.JEDI_COUNCIL_MEMBER));
        assertTrue(october2019.getLore().endsWith("Jedi Council member."));
        assertTrue(october2019.hasKeyword(Keyword.JEDI_COUNCIL_MEMBER));
    }

    @Test
    public void YodaKeeperOfThePeaceCancelsForceLightningForOneForceInsteadOfImmunity() {
        for (String id : new String[]{"202_4o", "202_4o1", "202_4"}) {
            var scn = scenario("L:yoda=" + id, "L:luke=1_19", "D:emperor=9_109", "D:lightning=9_136");
            var site = scn.GetLSStartingLocation();
            var luke = scn.GetLSCard("luke");
            var yoda = scn.GetLSCard("yoda");
            scn.StartGame();
            scn.MoveCardsToLocation(site, yoda, luke, scn.GetDSCard("emperor"));
            scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
            boolean original = !id.equals("202_4");
            assertEquals(id, !original, immune(scn, luke, Title.Force_Lightning));
            toPhase(scn, scn.DS, Phase.CONTROL, 6);
            assertEquals(id, original, scn.DSCardPlayAvailable(scn.GetDSCard("lightning")));
            if (original) {
                scn.DSPlayCard(scn.GetDSCard("lightning"));
                scn.DSChooseCard(luke);
                stepUntil(scn, () -> offered(scn, scn.LS, yoda, ""));
                int life = scn.GetLSLifeForceRemaining();
                scn.LSUseCardAction(yoda);
                for (int i = 0; i < 6 && !scn.AwaitingLSForceLossPayment(); ++i)
                    scn.PlayerPass(scn.GetDecidingPlayer());
                scn.LSPayForceLossFromReserveDeck();
                settle(scn);
                assertEquals(life - 1, scn.GetLSLifeForceRemaining());
                assertEquals(site, luke.getAtLocation());
                assertFalse(luke.isHit());
            }
        }
    }

    @Test
    public void YodaKeeperOfThePeaceLimitsBattleDestinyAtASystemToo() {
        for (String id : new String[]{"202_4o", "202_4o1", "202_4"}) {
            var scn = scenario("L:yoda=" + id, "L:falcon=1_143", "L:han=1_11", "L:tibrin=6_87", "D:devastator=1_301");
            var system = scn.GetLSCard("tibrin");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetDSCard("devastator"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("yoda"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            assertEquals(id, !id.equals("202_4"), scn.GetDSBattleDestinyLimit() == 1);
        }
    }
}

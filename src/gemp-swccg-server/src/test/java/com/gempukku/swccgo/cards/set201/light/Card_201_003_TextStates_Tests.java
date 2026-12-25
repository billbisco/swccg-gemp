package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;

/** Melas (V): original text (2018). */
public class Card_201_003_TextStates_Tests {
    @Test
    public void MelasOriginalText() {
        info("201_3o", "Printed", LocalDate.of(2018, 7, 8),
                "[Pilot] 2. Opponent's starships here may not 'cloak.' Smoke Screen is a Used Interrupt when targeting Melas.");
    }

    /** Light Side substitutes the character's ability for battle destiny with Smoke Screen; returns where it goes. */
    private static Zone smokeScreen(String melasId, String target) {
        var scn = scenario("L:melas=" + melasId, "L:luke=1_19", "L:smoke=5_69", "D:trooper=1_194");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("smoke"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("melas"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        stepUntil(scn, () -> offered(scn, scn.LS, scn.GetLSCard("smoke"), ""));
        scn.LSPlayCard(scn.GetLSCard("smoke"));
        scn.LSChooseCard(scn.GetLSCard(target));
        stepUntil(scn, () -> zone(scn.GetLSCard("smoke")).isCardPile());
        return zone(scn.GetLSCard("smoke"));
    }

    @Test
    public void MelasMakesSmokeScreenTargetingHimAUsedInterrupt() {
        assertEquals(Zone.USED_PILE, smokeScreen("201_3o", "melas"));
        assertEquals(Zone.LOST_PILE, smokeScreen("201_3o", "luke"));
        assertEquals(Zone.LOST_PILE, smokeScreen("201_3", "melas"));
    }

    @Test
    public void MelasStopsOpponentsStarshipsHereFromCloakingAndHasNoPipe() {
        for (String id : new String[]{"201_3o", "201_3"}) {
            var scn = scenario("L:melas=" + id, "L:falcon=1_143", "L:tibrin=6_87", "L:card=1_28", "D:infiltrator=12_182", "D:maul=12_101");
            var system = scn.GetLSCard("tibrin");
            var infiltrator = scn.GetDSCard("infiltrator");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), infiltrator);
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("melas"));
            scn.BoardAsPilot(infiltrator, scn.GetDSCard("maul"));
            boolean original = id.endsWith("o");
            assertEquals(id, original, scn.game().getModifiersQuerying().isCloakingCardProhibited(scn.gameState(), infiltrator));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, !original, offered(scn, scn.LS, scn.GetLSCard("melas"), "Place card from hand on Used Pile"));
        }
    }
}

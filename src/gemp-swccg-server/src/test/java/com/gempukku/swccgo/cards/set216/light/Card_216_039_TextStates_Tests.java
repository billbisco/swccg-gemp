package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_39 against the current card. */
public class Card_216_039_TextStates_Tests {
    @Test
    public void IAmPartOfTheLivingForcePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_39o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_39", "Printed", LocalDate.of(2021, 9, 3),
                "If your starting location had 'communing' in game text, deploy Communing and stack a Jedi with 'communing' in game text on it. Deploy up to three Effects that deploy on table and are always immune to Alter. Place Interrupt in Lost Pile.");
        assertEquals(5, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintIconCheck(card, List.of(Icon.INTERRUPT, Icon.EPISODE_I, Icon.VIRTUAL_SET_16));
    }

    @Test
    public void IAmPartOfTheLivingForcePrintedAlsoDeploysEffectsThatCostForce() {
        for (String id : new String[]{"216_39o", "216_39"}) {
            // I Feel The Conflict: "Use 2 Force to deploy on table", immune to Alter
            var scn = table(cards("interrupt", id, "communing", "216_24", "kenobi", "216_36", "conflict", "9_34", "father", "202_5"), cards(),
                    StartingSetup.LSStartingLocation("216_43"), StartingSetup.DefaultDSSpaceSystem);
            scn.DSDecided("0");
            scn.LSDecided("0");
            StartingSetup.DefaultDSSpaceSystem.Setup(scn);
            scn.LSChooseCard(scn.GetLSCard("starting-location"));
            scn.LSChooseCard(scn.GetLSCard("interrupt"));
            boolean chosen = false;
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions(); i++) {
                if (mayChoose(scn, LS, scn.GetLSCard("conflict"))) {
                    scn.LSChooseCard(scn.GetLSCard("conflict"));
                    chosen = true;
                }
                else step(scn);
            }
            assertTrue(scn.IsStackedOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi")));
            assertEquals(id.equals("216_39o"), chosen);
            assertEquals(chosen, scn.GetLSCard("conflict").getZone() == Zone.SIDE_OF_TABLE);
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("interrupt"));
        }
    }
}

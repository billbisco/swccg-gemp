package com.gempukku.swccgo.cards.set220.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Prisoner 2187 (V): the first published text (220_9o) against today's card (220_9). */
public class Card_220_009_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("leia=" + id, "tk=215_20", "corridor=215_7", "core=215_6", "trooper=1_28"), cards("vader=1_168", "storm=1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        return scn;
    }

    @Test
    public void Prisoner2187OriginalTextAndStats() {
        var card = identity("220_9o", "Printed", "While on Death Star (even if imprisoned): Force drain +1 where you have a Rebel stormtrooper, Leia may not be transferred, moves using landspeed for free, draws one battle destiny if unable to otherwise, and her game text may not be canceled.",
                Icon.REBEL, Icon.PREMIUM, Icon.WARRIOR, Icon.VIRTUAL_SET_20);
        characterStats(card, 6, 4, 3, 6);
        characterStats(LIBRARY.getSwccgoCardBlueprint("220_9"), 4, 4, 3, 6);
    }

    private int destinies(String id, boolean deathStar) {
        var scn = start(id);
        var site = deathStar ? scn.GetLSCard("corridor") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void Prisoner2187OriginalDrawsBattleDestinyOnlyOnDeathStar() {
        assertEquals(1, destinies("220_9o", true));
        assertEquals(0, destinies("220_9o", false));
        assertEquals(1, destinies("220_9", false));
    }

    @Test
    public void Prisoner2187OriginalAddsToForceDrainWithRebelStormtrooperEvenWhileImprisoned() {
        for (String id : new String[]{"220_9o", "220_9"}) {
            var scn = start(id);
            var elsewhere = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(elsewhere, scn.GetLSCard("tk"));
            float before = drain(scn, elsewhere, LS);
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("leia"));
            assertEquals(before + 1, drain(scn, elsewhere, LS), E);
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("vader"));
            scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("leia"));
            assertEquals(before, drain(scn, elsewhere, LS), E); //escorted, not imprisoned
            scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("leia"), scn.GetLSCard("corridor"));
            assertTrue(scn.GetLSCard("leia").isImprisoned());
            assertEquals(id.endsWith("o") ? before + 1 : before, drain(scn, elsewhere, LS), E);
        }
    }

    @Test
    public void Prisoner2187OriginalMovesForFreeOnDeathStar() {
        for (String id : new String[]{"220_9o", "220_9"}) {
            var scn = start(id);
            scn.MoveLocationToTable(scn.GetLSCard("core"));
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("leia"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetLSForcePileCount();
            scn.LSMoveCard(scn.GetLSCard("leia"), scn.GetLSCard("core"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSCard("core"), scn.GetLSCard("leia"));
            assertEquals(id.endsWith("o") ? 0 : 1, force - scn.GetLSForcePileCount());
        }
    }
}

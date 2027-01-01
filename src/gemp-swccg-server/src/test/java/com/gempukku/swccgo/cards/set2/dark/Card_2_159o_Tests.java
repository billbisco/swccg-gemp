package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jawa Blaster (printed) */
public class Card_2_159o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26"); // Queen Amidala
                }},
                new HashMap<>() {{
                    put("card", "2_159o"); // ?
                    put("jawa", "1_182"); // Jawa
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JawaBlasterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jawa Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.JAWA_WEAPON);
        }});
    }

    @Test
    public void JawaBlasterPrintedUsesNoForceToDeployOnJawa() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("jawa"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jawa"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Amidala has ability 4 and defense value 6. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"), target);
        scn.AttachCardsTo(scn.GetDSCard("jawa"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        for (int destiny : destinies) scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void JawaBlasterPrintedHitsCharacterWhenDestinyMinusOneExceedsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 6);
        assertTrue(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void JawaBlasterPrintedMissesCharacterWhenDestinyMinusOneEqualsAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 5);
        assertFalse(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void JawaBlasterPrintedExplodesWithJawaWhenDestinyIsZero() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 0);
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("jawa"));
    }
}

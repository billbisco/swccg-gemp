package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Vader's Lightsaber (printed) */
public class Card_1_324o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("enemy", "14_26"); // Queen Amidala
                }},
                new HashMap<>() {{
                    put("card", "1_324o"); // ?
                    put("owner", "1_168"); // Darth Vader
                    put("other", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void VadersLightsaberPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vader's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void VadersLightsaberPrintedUsesNoForceToDeployOnVader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("owner"), scn.GetDSCard("other"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("other")));
        scn.DSChooseCard(scn.GetDSCard("owner"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("owner"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing two destiny. Amidala has ability 4 and defense value 6. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("owner"), target);
        scn.AttachCardsTo(scn.GetDSCard("owner"), scn.GetDSCard("card"));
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
    public void VadersLightsaberPrintedHitsCharacterAndResetsForfeitWhenTwoDestinyExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("enemy"), scn, 2, 3);
        assertTrue(scn.GetLSCard("enemy").isHit());
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("enemy")));
    }

    @Test
    public void VadersLightsaberPrintedMissesCharacterWhenTwoDestinyEqualAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("enemy"), scn, 2, 2);
        assertFalse(scn.GetLSCard("enemy").isHit());
    }

    @Test
    public void VadersLightsaberPrintedAddsOneToForceDrainWherePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("owner"));
        scn.AttachCardsTo(scn.GetDSCard("owner"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}

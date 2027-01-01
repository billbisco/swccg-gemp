package com.gempukku.swccgo.cards.set5.light;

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

/** Luke's Blaster Pistol (printed) */
public class Card_5_090o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_90o"); // ?
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("guard", "1_26"); // Rebel Guard
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("scout", "3_156"); // Blizzard Scout 1
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LukesBlasterPistolPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's Blaster Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void LukesBlasterPistolPrintedUsesOneForceToDeployOnLuke() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("guard"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(1);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("guard")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LukesBlasterPistolPrintedUsesThreeForceToDeployOnOtherWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetLSCard("guard"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("guard")));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("trooper"), scn.GetLSCard("card")));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Boba Fett has ability 3 and armor 5. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), target);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        for (int destiny : destinies) scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LukesBlasterPistolPrintedHitsCharacterWhenDestinyExceedsAbilityNotDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 3);
        assertTrue(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void LukesBlasterPistolPrintedMissesCharacterWhenDestinyDoesNotExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 2);
        assertFalse(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void LukesBlasterPistolPrintedHitsVehicleWhenDestinyExceedsArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("scout"), scn, 5);
        assertTrue(scn.GetDSCard("scout").isHit());
    }

    @Test
    public void LukesBlasterPistolPrintedMissesVehicleWhenDestinyDoesNotExceedArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("scout"), scn, 4);
        assertFalse(scn.GetDSCard("scout").isHit());
    }

    @Test
    public void LukesBlasterPistolPrintedTargetedByLukeLosesImmunityToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("vader"), scn, 0);
        assertFalse(scn.GetDSCard("vader").isHit());
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
    }
}

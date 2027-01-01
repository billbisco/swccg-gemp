package com.gempukku.swccgo.cards.set5.dark;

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

/** Boba Fett's Blaster Rifle (printed) */
public class Card_5_179o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26"); // Queen Amidala
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "5_179o"); // ?
                    put("boba", "5_91"); // Boba Fett
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BobaFettsBlasterRiflePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Boba Fett's Blaster Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void BobaFettsBlasterRiflePrintedUsesOneForceToDeployOnBobaFett() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedUsesThreeForceToDeployOnOtherBountyHunter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("dengar"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("dengar"), scn.GetDSCard("card")));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Amidala has ability 4 and defense value 6. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), target);
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        for (int destiny : destinies) scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void BobaFettsBlasterRiflePrintedHitsCharacterWhenDestinyExceedsAbilityNotDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 5);
        assertTrue(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedMissesCharacterWhenDestinyDoesNotExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 4);
        assertFalse(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedHitsVehicleWhenDestinyExceedsArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 4);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedMissesVehicleWhenDestinyDoesNotExceedArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 3);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedFiresRepeatedlyForOneForceEachTime() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard("amidala"));
        scn.AttachCardsTo(scn.GetDSCard("boba"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("amidala").isHit());
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("amidala").isHit());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettsBlasterRiflePrintedMayDeployAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetLSCard("amidala"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("boba"), scn.GetDSCard("card")));
    }
}

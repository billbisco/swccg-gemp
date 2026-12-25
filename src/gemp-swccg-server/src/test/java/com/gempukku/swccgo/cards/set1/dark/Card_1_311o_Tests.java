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

/** Assault Rifle (printed) */
public class Card_1_311o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "14_26"); // Queen Amidala
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "1_311o"); // ?
                    put("trooper", "1_194"); // Stormtrooper
                    put("mosep", "2_97"); // Mosep
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AssaultRiflePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Assault Rifle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void AssaultRiflePrintedUsesThreeForceToDeployOnWarrior() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("mosep"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("mosep")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Amidala has ability 4 and defense value 6. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), target);
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        for (int destiny : destinies) scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void AssaultRiflePrintedHitsCharacterWhenDestinyExceedsAbilityNotDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 4);
        assertTrue(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void AssaultRiflePrintedMissesCharacterWhenDestinyDoesNotExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("amidala"), scn, 3);
        assertFalse(scn.GetLSCard("amidala").isHit());
    }

    @Test
    public void AssaultRiflePrintedHitsVehicleWhenDestinyExceedsArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 4);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void AssaultRiflePrintedMissesVehicleWhenDestinyDoesNotExceedArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetLSCard("speeder"), scn, 3);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void AssaultRiflePrintedFiresIntoBattleAtAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("amidala"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("amidala")));
    }
}

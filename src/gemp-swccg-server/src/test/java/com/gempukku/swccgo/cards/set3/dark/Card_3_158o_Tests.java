package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** AT-AT Cannon (printed) */
public class Card_3_158o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooperL", "1_28"); // Rebel Trooper
                    put("speeder", "3_66"); // Rogue 1
                    put("pilotL", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("card", "3_158o"); // ?
                    put("walker", "3_154"); // Blizzard 1
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ATATCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("AT-AT Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.AT_AT_CANNON);
        }});
    }

    @Test
    public void ATATCannonPrintedUsesTwoForceToDeployOnATAT() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard("walker"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("walker"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Blizzard 1, at Mos Eisley, fires at the given target in a battle at the adjacent Marketplace. */
    private VirtualTableScenario GetFired(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("walker"), scn.GetLSCard("trooperL"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("pilotL"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("speeder")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooperL")));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ATATCannonPrintedMayNotFireInBattleAtItsOwnSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureDSForcePile(2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Fire"));
    }

    @Test
    public void ATATCannonPrintedHitsCharacterWhenDestinyPlusOneExceedsAbility() {
        var scn = GetFired("luke", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void ATATCannonPrintedMissesCharacterWhenDestinyPlusOneEqualsAbility() {
        var scn = GetFired("luke", 3);
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void ATATCannonPrintedHitsVehicleWhenDestinyPlusTwoExceedsManeuver() {
        var scn = GetFired("speeder", 3);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void ATATCannonPrintedMissesVehicleWhenDestinyPlusTwoEqualsManeuver() {
        var scn = GetFired("speeder", 2);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }
}

package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Flawless Marksmanship */
public class Card_7_250_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "7_250"); // Flawless Marksmanship
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("battery", "1_323"); // Turbolaser Battery
                    put("vader", "1_168"); // Darth Vader
                    put("blaster", "1_317"); // Imperial Blaster
                    put("beam", "2_111"); // Death Star Tractor Beam
                    put("deathStar", "2_143"); // Death Star
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FlawlessMarksmanshipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Flawless Marksmanship", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A Star Destroyer fires its Turbolaser Battery at an X-wing (defense value 4), drawing two destiny less 5. */
    private VirtualTableScenario GetFireScenario(int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.PrepareDSDestiny(secondDestiny);
        scn.PrepareDSDestiny(firstDestiny);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("battery"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        PassUntil(scn, "About to draw weapon destiny");
        return scn;
    }

    /** Passes until a destiny card is about to be drawn, when the Interrupt may be played. */
    private void PassUntil(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable(text); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.DSDecisionAvailable(text));
    }

    private boolean IsHitWith(String mode, int firstDestiny, int secondDestiny) {
        var scn = GetFireScenario(firstDestiny, secondDestiny);
        scn.DSPlayCard(scn.GetDSCard("card"), mode);
        scn.PassAllResponses();
        assertInZone(mode.contains("2") ? Zone.USED_PILE : Zone.LOST_PILE, scn.GetDSCard("card"));
        return scn.GetLSCard("xwing").isHit();
    }

    @Test
    public void FlawlessMarksmanshipUsedAddsTwoToOnlyOneStarshipWeaponDestiny() {
        assertTrue(IsHitWith("Add 2", 4, 4)); // 4 + 2 + 4 - 5 > 4
        assertFalse(IsHitWith("Add 2", 4, 3)); // 4 + 2 + 3 - 5 = 4
    }

    @Test
    public void FlawlessMarksmanshipLostAddsFourToOnlyOneStarshipWeaponDestiny() {
        assertTrue(IsHitWith("Add 4", 3, 3)); // 3 + 4 + 3 - 5 > 4
        assertFalse(IsHitWith("Add 4", 3, 2)); // 3 + 4 + 2 - 5 = 4
    }

    @Test
    public void FlawlessMarksmanshipIsOptional() {
        var scn = GetFireScenario(4, 4);
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void FlawlessMarksmanshipDoesNotAddToCharacterWeaponDestiny() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        PassUntil(scn, "ABOUT_TO_DRAW_DESTINY_CARD"); // no "About to draw weapon destiny" response is offered
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    /** The Death Star Tractor Beam draws two destiny against the X-wing (defense value 4) at the end of a battle. */
    private boolean IsCapturedWith(String mode, int firstDestiny, int secondDestiny) {
        var scn = GetScenario();
        var system = scn.GetDSCard("deathStar");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(scn.GetDSCard("bay"), scn.GetDSCard("beam"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.PrepareDSDestiny(secondDestiny);
        scn.PrepareDSDestiny(firstDestiny);
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.DSUseCardAction(scn.GetDSCard("beam"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        PassUntil(scn, "About to draw tractor beam destiny");
        scn.DSPlayCard(scn.GetDSCard("card"), mode);
        scn.PassAllResponses();
        return scn.DS.equals(scn.GetLSCard("xwing").getOwner()); // a captured starship without a pilot character is stolen;
    }

    @Test
    public void FlawlessMarksmanshipAddsToOneTractorBeamDestiny() {
        assertTrue(IsCapturedWith("Add 2", 1, 2)); // 1 + 2 + 2 > 4
        assertFalse(IsCapturedWith("Add 2", 1, 1)); // 1 + 2 + 1 = 4
        assertTrue(IsCapturedWith("Add 4", 1, 0)); // 1 + 4 + 0 > 4
        assertFalse(IsCapturedWith("Add 4", 0, 0)); // 0 + 4 + 0 = 4
    }
}

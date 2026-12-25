package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Carbon-Freezing */
public class Card_5_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("release", "6_75"); // Someone Who Loves You
                }},
                new HashMap<>() {{
                    put("card", "5_114"); // Carbon-Freezing
                    put("chamber", "5_166"); // Cloud City: Carbonite Chamber
                    put("console", "5_107"); // Carbonite Chamber Console
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CarbonFreezingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Carbon-Freezing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void CarbonFreezingDeploysOnlyOnCarboniteChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("card")));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Dark Side, controlling the chamber with a console there, freezes captive Han with the given destiny (+5). */
    private VirtualTableScenario GetFrozen(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("card"), scn.GetDSCard("console"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Perform Carbon-Freezing");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CarbonFreezingFreezesCaptiveAndCostsEightForceWhenDestinyIsEleven() {
        var scn = GetFrozen(6);
        assertTrue(scn.GetLSCard("han").isFrozen());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetDSCard("card")));
        int life = scn.GetLSLifeForceRemaining();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 8, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void CarbonFreezingHasNoResultWhenDestinyIsTen() {
        var scn = GetFrozen(5);
        assertFalse(scn.GetLSCard("han").isFrozen());
        assertTrue(scn.GetLSCard("han").isCaptive());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("card")));
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void CarbonFreezingLosesCaptiveWhenDestinyIsLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("trooper"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Perform Carbon-Freezing");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("han"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("card")));
    }

    @Test
    public void CarbonFreezingLostWhenFrozenCaptiveReleased() {
        var scn = GetFrozen(6);
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("release"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("release"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("han").isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
}

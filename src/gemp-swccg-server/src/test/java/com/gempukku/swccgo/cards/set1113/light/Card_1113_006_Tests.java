package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.cards.legacy.EyesInTheDarkDejarikTestBase;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.logic.modifiers.ModifierType;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Eyes In The Dark (Original Virtual Set 13). Same text as the Legacy printing (1240_85) except it names
 * [Virtual Set 9] Wipe Them Out, All Of Them; the dejarik clauses are covered by EyesInTheDarkDejarikTestBase.
 */
public class Card_1113_006_Tests extends EyesInTheDarkDejarikTestBase {
    @Override
    protected String eyesBlueprintId() {
        return "1113_6";
    }

    @Test
    public void EyesInTheDarkStatsIconsAndKeywordsAreCorrect() {
        var scn = GetDejarikScenario();
        var card = scn.GetLSCard("eyes").getBlueprint();
        assertEquals("Eyes In The Dark", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DEPLOYS_ON_SITE)));
    }

    /**
     * [Virtual Set 9] Wipe Them Out on table; the Light Side's only non-battleground site is a holosite, with or
     * without Eyes In The Dark. Returns at the Dark Side's chance to use Wipe in the Light Side's draw phase.
     */
    private boolean WipeCountsTheHolosite(boolean eyesOnHolosite) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("eyes", "1113_6");
                    put("holosite", "2_63");
                }},
                new HashMap<>() {{
                    put("wipe", "1109_50");
                }},
                35, 35,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("holosite"));
        scn.AttachCardsTo(eyesOnHolosite ? scn.GetLSCard("holosite") : scn.GetDSStartingLocation(), scn.GetLSCard("eyes"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("wipe"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        return scn.DSCardActionAvailable(scn.GetDSCard("wipe"), "Retrieve 1 Force");
    }

    @Test
    public void EyesInTheDarkMakesWipeThemOutIgnoreTheHolositeItIsOn() {
        assertFalse(WipeCountsTheHolosite(true));
    }

    @Test
    public void EyesInTheDarkElsewhereDoesNotMakeWipeThemOutIgnoreAHolosite() {
        assertTrue(WipeCountsTheHolosite(false));
    }

    @Test
    public void EyesInTheDarkDoesNotCancelWipeThemOutsGameText() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("eyes", "1113_6");
                    put("holosite", "2_63");
                }},
                new HashMap<>() {{
                    put("wipe", "1109_50");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("holosite"));
        scn.AttachCardsTo(scn.GetLSCard("holosite"), scn.GetLSCard("eyes"), scn.GetDSCard("wipe"));
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("wipe")));
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eyes", "1113_6");
                    put("holo", "2_63");
                    put("beggar", "1240_89"); // any Effect of yours (Scrambled Transmission (V))
                }},
                new HashMap<>() {{
                    put("wipe9", "1109_50");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EyesInTheDarkDeploysOnlyOnAHolosite() {
        var scn = GetScenario();
        var eyes = scn.GetLSCard("eyes");

        scn.StartGame();
        scn.MoveCardsToLSHand(eyes);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureForcePile(scn.LS, 8);
        assertFalse(scn.LSCardPlayAvailable(eyes));

        var scn2 = GetScenario();
        var eyes2 = scn2.GetLSCard("eyes");
        var holo2 = scn2.GetLSCard("holo");
        scn2.StartGame();
        scn2.MoveLocationToTable(holo2);
        scn2.MoveCardsToLSHand(eyes2);
        scn2.SkipToLSTurn(Phase.DEPLOY);
        scn2.EnsureForcePile(scn2.LS, 8);
        assertTrue(scn2.LSCardPlayAvailable(eyes2));
        scn2.LSDeployCard(eyes2);
        scn2.LSChooseCard(holo2);
        scn2.PassAllResponses();
        assertEquals(holo2, eyes2.getAttachedTo());
    }

    @Test
    public void EyesInTheDarkYourEffectsHereMayNotBeSuspended() {
        var scn = GetScenario();
        var eyes = scn.GetLSCard("eyes");
        var holo = scn.GetLSCard("holo");
        var beggar = scn.GetLSCard("beggar");

        scn.StartGame();
        scn.MoveLocationToTable(holo);
        scn.AttachCardsTo(holo, eyes);
        var mq = scn.game().getModifiersQuerying();
        assertFalse(mq.getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_BE_SUSPENDED, eyes).isEmpty());

        // An Effect of yours that is not here is not protected.
        scn.MoveCardsToLSSideOfTable(beggar);
        assertTrue(mq.getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_BE_SUSPENDED, beggar).isEmpty());
    }
}

package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1230_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("jungle", "1_137");
                    put("cantina", "1_128");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("cane", "1230_25");
                    put("vader", "1_168");
                }},
                10, 10,
                StartingSetup.LSStartingLocation("1_125"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CaneAdissStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cane").getBlueprint();
        assertEquals("Cane Adiss", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CaneAdissDoesNotDeployYetWhenTheForceDrainIsOnlyInitiated() {
        var scn = GetScenario();
        var cane = scn.GetDSCard("cane");
        var luke = scn.GetLSCard("luke");
        var trash = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(trash, luke);
        scn.MoveCardsToDSHand(cane);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(trash));
        scn.LSForceDrainAt(trash);
        assertFalse(scn.DSCardPlayAvailable(cane));
    }

    /** Luke Force drains at the named site; passes until Dark may play Cane Adiss after the drain. */
    private boolean mayPlayAfterDrain(VirtualTableScenario scn, PhysicalCardImpl site, boolean withSaber) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        if (withSaber) {
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("cane"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        if (withSaber) {
            scn.DSPass();
            scn.LSChooseAction("Add 1 to Force drain");
        }
        for (int i = 0; i < 40 && !mayPlayCane(scn)
                && (scn.AwaitingDSForceLossPayment() || scn.GetCurrentDecision().getText().toLowerCase().contains("response")); i++) {
            if (scn.AwaitingDSForceLossPayment()) {
                scn.DSPayForceLossFromReserveDeck();
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        return mayPlayCane(scn);
    }

    private boolean mayPlayCane(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("cane"));
    }

    private VirtualTableScenario withSite(String key) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(key));
        return scn;
    }

    @Test
    public void CaneAdissDeploysOnOpponentsNonBattlegroundSiteAfterTheirForceDrainThere() {
        var scn = withSite("jungle");
        var jungle = scn.GetLSCard("jungle");
        assertTrue(mayPlayAfterDrain(scn, jungle, false));
        scn.DSPlayCard(scn.GetDSCard("cane"));
        scn.DSChooseCard(jungle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, scn.GetDSCard("cane")));
    }

    @Test
    public void CaneAdissDeploysAnywhereAfterAForceDrainForMoreThanTwoForce() {
        var scn = withSite("cantina");
        assertTrue(mayPlayAfterDrain(scn, scn.GetLSCard("cantina"), true));
    }

    @Test
    public void CaneAdissDoesNotDeployAfterAForceDrainForTwoAtABattleground() {
        var scn = withSite("cantina");
        assertFalse(mayPlayAfterDrain(scn, scn.GetLSCard("cantina"), false));
    }

    /** Cane Adiss on the Yavin 4 Jungle, in your deploy phase with the given Force. */
    private VirtualTableScenario onJungle(int force) {
        var scn = withSite("jungle");
        var jungle = scn.GetLSCard("jungle");
        scn.MoveCardsToLocation(jungle, scn.GetLSCard("luke"));
        scn.AttachCardsTo(jungle, scn.GetDSCard("cane"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void CaneAdissYourCharactersDeployThereForOneLess() {
        var scn = onJungle(5);
        scn.DSDeployCard(scn.GetDSCard("vader"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("jungle")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetLSCard("jungle"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        //Luke is still there, so you do not control the site
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jungle"), scn.GetDSCard("cane")));
    }

    @Test
    public void CaneAdissGoesToUsedPileAndOpponentLosesTwoForceWhenYouControlTheSite() {
        var scn = withSite("jungle");
        var jungle = scn.GetLSCard("jungle");
        scn.AttachCardsTo(jungle, scn.GetDSCard("cane"));
        scn.MoveCardsToLocation(jungle, scn.GetDSCard("vader"));
        int before = scn.GetLSLostPileCount();
        scn.DSActivateMaxForceAndPass();
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetLSLostPileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("cane")));
    }
}

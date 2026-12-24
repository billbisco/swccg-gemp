package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_1230_090B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("optimism", "1230_90");
                    put("luke", "1_19");
                    put("droid", "1_5");
                    put("cantina", "1_128");
                    put("swamp", "4_87");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void LetsKeepALittleOptimismHereStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("optimism").getBlueprint();
        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LetsKeepALittleOptimismHereGameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("optimism");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertTrue(card.getBlueprint().hasVirtualSuffix());
    }

    /** Vader at the Cantina (2 Light side Force icons); optionally Optimism on Luke at your site, targeting Vader. */
    private VirtualTableScenario withVaderAtCantina(boolean onTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("optimism"));
        if (onTable) {
            scn.SkipToLSTurn(Phase.DEPLOY);
            deployOptimism(scn);
            scn.PassAllResponses();
        }
        return scn;
    }

    private void deployOptimism(VirtualTableScenario scn) {
        scn.LSDeployCard(scn.GetLSCard("optimism"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponsesUntil("Choose");
        scn.LSChooseCard(scn.GetDSCard("vader"));
    }

    @Test
    public void LetsKeepALittleOptimismHereDeploysOnYourNonDroidAtABattlegroundSite() {
        var scn = withVaderAtCantina(false);
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("optimism"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("droid")));
        //at a site that is no battleground
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("obiwan")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void LetsKeepALittleOptimismHereNeedsADarkJediAtASite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("optimism"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("optimism")));
    }

    /** Force you lose to Vader's Force drain at the Cantina. */
    private int lostToDrain(VirtualTableScenario scn) {
        int before = scn.GetLSLostPileCount();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("cantina"));
        scn.PassAllResponsesUntil("Force to lose");
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void LetsKeepALittleOptimismHereLimitsForceDrainLossAtTargetsLocationToOne() {
        assertEquals(1, lostToDrain(withVaderAtCantina(true)));
    }

    @Test
    public void LetsKeepALittleOptimismHereWithoutItTheForceDrainCostsTwo() {
        assertEquals(2, lostToDrain(withVaderAtCantina(false)));
    }

    @Test
    public void LetsKeepALittleOptimismHereCharacterMayNotMove() {
        var scn = withVaderAtCantina(true);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("luke")));
    }

    @Test
    public void LetsKeepALittleOptimismHereIsCanceledWhenReachedByTarget() {
        var scn = withVaderAtCantina(true);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("optimism")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("optimism"));
    }
}

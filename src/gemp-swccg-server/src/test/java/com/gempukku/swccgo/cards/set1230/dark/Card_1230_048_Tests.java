package com.gempukku.swccgo.cards.set1230.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sacrifice", "1230_48");
                    put("controls", "1_210");
                    put("order", "8_118");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sacrifice").getBlueprint();
        assertEquals("Sacrifice", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sacrifice");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(4, scn.GetDestiny(card), scn.epsilon);
    }

    /** The given player initiates a battle at Marketplace; Dark holds Sacrifice and has the named Effect on table. */
    private VirtualTableScenario battleInitiated(boolean byOpponent, String effect) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard(effect));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sacrifice"));
        if (byOpponent) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(1);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
        } else {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(1);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
        }
        scn.PassForceUseResponses();
        if (byOpponent) {
            scn.LSPass();
        }
        return scn;
    }

    /** Passes responses until you may play the card; false if that never comes. */
    private boolean mayPlay(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("sacrifice"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("sacrifice"));
    }

    private void playSacrifice(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("sacrifice"));
        scn.DSChooseCard(scn.GetDSCard("controls"));
    }

    @Test
    public void SacrificePlacesTheEffectInUsedPileAndActivatesUpToItsDestiny() {
        var scn = battleInitiated(true, "controls");
        int before = scn.GetDSForcePileCount();
        playSacrifice(scn, 4);
        scn.PassAllResponsesUntil("Choose Force to activate");
        assertEquals(0, scn.DSGetChoiceMin());
        assertEquals(5, scn.DSGetChoiceMax());
        scn.DSDecided(5);
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("controls")));
        assertEquals(before + 5, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void SacrificeActivatesNothingWhenDestinyEqualsTheEffectsDestiny() {
        var scn = battleInitiated(true, "controls");
        int before = scn.GetDSForcePileCount();
        playSacrifice(scn, 5);
        scn.PassAllResponses();
        assertEquals(before, scn.GetDSForcePileCount());
        assertFalse(scn.GetDSUsedPile().contains(scn.GetDSCard("controls"))); // "if" also covers placing the target
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("sacrifice")));
    }

    @Test
    public void SacrificeCannotTargetAnEffectImmuneToAlter() {
        var scn = battleInitiated(true, "order");
        assertFalse(mayPlay(scn));
    }

    @Test
    public void SacrificeCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = battleInitiated(false, "controls");
        assertFalse(mayPlay(scn));
    }
}

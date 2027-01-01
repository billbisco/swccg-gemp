package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.logic.effects.ReleaseCaptiveEffect;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1220_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cape", "2_35"); // Luke's Cape
                }},
                new HashMap<>() {{
                    put("bounty", "1220_27");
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
    public void BountyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Bounty", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BountyMakesForceDrainsPlusOneHereWhenAttachedToACaptive() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader);
        scn.CaptureCardWith(vader, luke);
        float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS);
        scn.AttachCardsTo(luke, bounty);
        assertEquals(before + 1, scn.game().getModifiersQuerying().getForceDrainAmount(
                scn.gameState(), site, scn.DS), scn.epsilon);
    }

    @Test
    public void BountyPlacesAReleasedCaptiveAndCardsOnThemInOwnersUsedPile() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var cape = scn.GetLSCard("cape");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.CaptureCardWith(vader, luke);
        scn.AttachCardsTo(luke, bounty, cape);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(vader, new ReleaseCaptiveEffect(new TopLevelGameTextAction(vader, vader.getCardId()), luke));
        scn.LSChoose("Rally");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to put on Used Pile");
        scn.LSChooseCard(cape);
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(luke));
        assertTrue(scn.GetLSUsedPile().contains(cape));
        assertTrue(scn.GetDSUsedPile().contains(bounty));
    }
}

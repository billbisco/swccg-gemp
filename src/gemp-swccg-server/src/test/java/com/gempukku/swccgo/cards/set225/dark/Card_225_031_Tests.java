package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Client's Bounty */
public class Card_225_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "225_31");
                    put("dengar", "4_100");
                    put("client", "214_10");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheClientsBountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Client's Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Control));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TheClientsBountyDeploysOnOpponentsJustDeployedCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("card")));
    }

    @Test
    public void TheClientsBountyMayRevealTopCardsOfReserveDecksOncePerTurnIfBountyHunterHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dengar"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Force retrieved when Luke, with the bounty on him, is captured by a stormtrooper. */
    private int GetRetrieved(boolean withClient) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetDSCard("card"));
        if (withClient)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("client"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("trooper"), new CaptureCharacterOnTableEffect(new TopLevelGameTextAction(scn.GetDSCard("trooper"), scn.DS, scn.GetDSCard("trooper").getCardId()), scn.GetLSCard("luke")));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card"));
        return 4 - scn.GetDSLostPileCount();
    }

    @Test
    public void TheClientsBountyRetrievesTwoForceOrThreeWithTheClientAndReturnsToHandWhenCharacterIsAboutToBeCaptured() {
        assertEquals(2, GetRetrieved(false));
        assertEquals(3, GetRetrieved(true));
    }
}

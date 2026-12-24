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
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("chewie", "2_3");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("palace", "6_171");
                    put("none", "1230_43");
                }},
                20, 20,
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
    public void NoneShallPassStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("none").getBlueprint();
        assertEquals("None Shall Pass", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Light Side deploys a character with the Interrupt in Dark Side's hand; true if it may be played on that character. */
    private boolean mayBePlayed(VirtualTableScenario scn, String character, boolean toPalace, int yourForce) {
        var palace = scn.GetDSCard("palace");
        var none = scn.GetDSCard("none");
        scn.StartGame();
        scn.MoveLocationToTable(palace);
        scn.MoveCardsToDSHand(none);
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.EnsureDSForcePile(yourForce);
        scn.DrainDSForcePileTo(yourForce);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(toPalace ? palace : scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions()
                && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(none)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSCardPlayAvailable(none);
    }

    @Test
    public void NoneShallPassPlacesTheCharacterUnderOpponentsForcePileAndTheyMayDrawTwoCards() {
        var scn = GetScenario();
        assertTrue(mayBePlayed(scn, "luke", true, 1));
        int hand = scn.GetLSHandCount();
        scn.DSPlayCard(scn.GetDSCard("none"));
        scn.PassAllResponsesUntil("draw two cards");
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard("luke"), scn.GetLSForcePile().getLast());
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetLSHandCount());
    }

    @Test
    public void NoneShallPassOpponentMayDeclineToDraw() {
        var scn = GetScenario();
        assertTrue(mayBePlayed(scn, "chewie", true, 1));
        int hand = scn.GetLSHandCount();
        scn.DSPlayCard(scn.GetDSCard("none"));
        scn.PassAllResponsesUntil("draw two cards");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
    }

    @Test
    public void NoneShallPassCannotBePlayedOnLeiaOrAtAnotherSiteOrWithoutForce() {
        assertFalse(mayBePlayed(GetScenario(), "leia", true, 1));
        assertFalse(mayBePlayed(GetScenario(), "luke", false, 1));
        assertFalse(mayBePlayed(GetScenario(), "luke", true, 0));
    }
}

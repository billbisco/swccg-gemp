package com.gempukku.swccgo.cards.set1109.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("luke2", "1_21");
                }},
                new HashMap<>() {{
                    put("esb", "1109_34");
                    put("endor", "8_157");
                    put("bunker", "8_160");
                    put("back", "8_159");
                    put("forest", "8_161");
                    put("scout", "8_92");
                    put("atst", "8_171");
                    put("trooper", "1_194");
                    put("aratech", "8_117");
                    put("carida", "8_156");
                    put("escort", "9_131");
                    put("order", "8_118");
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

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void EstablishSecretBaseStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("esb").getBlueprint();
        assertEquals("Establish Secret Base", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertFalse(card.isLegacy());
    }

    @Test
    public void EstablishSecretBaseSitsAttachedOnEndorSystem() {
        var scn = GetScenario();
        var esb = scn.GetDSCard("esb");
        var endor = scn.GetDSCard("endor");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLocation(endor, esb);
        assertInZone(Zone.ATTACHED, esb);
    }

    private VirtualTableScenario onEndor(boolean baseOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        if (baseOnTable) {
            scn.AttachCardsTo(scn.GetDSCard("endor"), scn.GetDSCard("esb"));
        }
        return scn;
    }

    @Test
    public void EstablishSecretBaseDeploysOnEndorSystemIfYouControlBunker() {
        var scn = onEndor(false);
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("esb"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("esb"));
        scn.DSChooseCard(scn.GetDSCard("endor"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("endor"), scn.GetDSCard("esb")));
    }

    @Test
    public void EstablishSecretBaseDoesNotDeployWithoutControlOfBunker() {
        var scn = onEndor(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("esb"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("esb")));
    }

    /** Force that Light generates at Dark Forest with the named Dark card there. */
    private float lightForceAtForest(VirtualTableScenario scn, String key) {
        var forest = scn.GetDSCard("forest");
        scn.MoveCardsToLocation(forest, scn.GetDSCard(key));
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), forest, scn.LS);
    }

    @Test
    public void EstablishSecretBaseCancelsOpponentsForceGenerationWhereYouControlWithAnAtStOrBikerScout() {
        assertEquals(1, lightForceAtForest(onEndor(false), "scout"), 0.001f);
        assertEquals(0, lightForceAtForest(onEndor(true), "scout"), 0.001f);
        assertEquals(0, lightForceAtForest(onEndor(true), "atst"), 0.001f);
        //control without either
        assertEquals(1, lightForceAtForest(onEndor(true), "trooper"), 0.001f);
    }

    @Test
    public void EstablishSecretBaseDoesNotCancelForceGenerationAtAnEndorSiteYouDoNotControl() {
        var scn = onEndor(true);
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("luke2"));
        assertEquals(1, lightForceAtForest(scn, "scout"), scn.epsilon);
    }

    @Test
    public void EstablishSecretBaseDeploysAratechCorporationOrAnEndorEffectOnceInYourDeployPhase() {
        var scn = onEndor(true);
        var base = scn.GetDSCard("esb");
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("aratech"), scn.GetDSCard("escort"), scn.GetDSCard("order"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(base, "Deploy card from Reserve Deck");
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("aratech")));
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("escort")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("order")));
        scn.DSChooseCard(scn.GetDSCard("escort"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("escort"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(base, "Deploy card from Reserve Deck"));
    }

    @Test
    public void EstablishSecretBaseMayDeployACardInEachOfYourDeployPhasesOnly() {
        var scn = onEndor(true);
        var base = scn.GetDSCard("esb");
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(base, "Deploy card from Reserve Deck"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(base, "Deploy card from Reserve Deck"));
    }
}

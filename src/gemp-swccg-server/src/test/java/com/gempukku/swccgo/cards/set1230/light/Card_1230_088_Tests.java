package com.gempukku.swccgo.cards.set1230.light;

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

public class Card_1230_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wonder", "1230_88");
                    put("han", "1_11");
                    put("dodonna", "1_10");
                    put("obiwan", "1_21");
                    put("leiarifle", "108_2");
                    put("momaw", "1_20");
                    put("door", "8_69");
                    put("endor", "8_68");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("blaster", "1_317");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wonder").getBlueprint();
        assertEquals("I Wonder Who They Found", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wonder");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        assertEquals("I Wonder Who They Found", card.getTitle());
        assertTrue(card.getBlueprint().hasVirtualSuffix());
    }

    private VirtualTableScenario onHan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("wonder"));
        return scn;
    }

    @Test
    public void IWonderWhoTheyFoundDeploysOnHanOrBackDoorForTwoForceAndDrawsTheTopCardOfUsedPile() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var wonder = scn.GetLSCard("wonder");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han, scn.GetLSCard("dodonna"));
        scn.MoveCardsToLSHand(wonder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(wonder);
        assertTrue(selectable(scn, scn.LS, han));
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("door")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("dodonna")));
        scn.LSChooseCard(han);
        int hand = scn.GetLSHandCount();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, wonder));
        //the 2 Force used went to Used Pile and its top card was drawn
        assertEquals(1, scn.GetLSUsedPileCount());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void IWonderWhoTheyFoundRebelsExceptJediAndPermanentWeaponsAreDefenseValuePlusTwoAndImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("dodonna"), scn.GetLSCard("obiwan"), scn.GetLSCard("leiarifle"), scn.GetLSCard("momaw"));
        String[] keys = {"dodonna", "obiwan", "leiarifle", "momaw"};
        int[] before = new int[4];
        for (int i = 0; i < 4; i++) {
            before[i] = scn.GetDefense(scn.GetLSCard(keys[i]));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("wonder"));
        assertEquals(before[0] + 2, scn.GetDefense(scn.GetLSCard("dodonna")));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("dodonna")), scn.epsilon);
        for (int i = 1; i < 4; i++) {
            assertEquals(before[i], scn.GetDefense(scn.GetLSCard(keys[i])));
        }
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("momaw")), scn.epsilon);
    }

    /** A Stormtrooper fires at the named Rebel at the given site; up to your chance to respond with the Effect. */
    private boolean mayCancelWeapon(VirtualTableScenario scn, PhysicalCardImpl site) {
        var target = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(site, target, scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(target);
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.LSDecisionAvailable("response") && scn.LSCardActionAvailable(scn.GetLSCard("wonder"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.LSDecisionAvailable("response") && scn.LSCardActionAvailable(scn.GetLSCard("wonder"));
    }

    @Test
    public void IWonderWhoTheyFoundMayBePlacedOutOfPlayToCancelTargetingByAWeaponAtSameSite() {
        var scn = onHan();
        assertTrue(mayCancelWeapon(scn, scn.GetLSStartingLocation()));
        scn.LSUseCardAction(scn.GetLSCard("wonder"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("wonder"));
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void IWonderWhoTheyFoundCancelingTheTargetingMayBeDeclined() {
        var scn = onHan();
        assertTrue(mayCancelWeapon(scn, scn.GetLSStartingLocation()));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetLSCard("wonder")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void IWonderWhoTheyFoundCannotCancelAWeaponAtAnUnrelatedSite() {
        var scn = onHan();
        assertFalse(mayCancelWeapon(scn, scn.GetDSStartingLocation()));
        assertTrue(scn.GetLSCard("luke").isHit());
    }
}

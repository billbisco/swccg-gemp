package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_093_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bidding", "4_42");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("needa", "4_93");
                    put("avenger", "4_166");
                    put("devastator", "1_302");
                    put("vader", "1_168");
                    put("wilderness", "1_223");
                    put("system", "1_289");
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
    public void CaptainNeedaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("needa").getBlueprint();

        assertEquals("Captain Needa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    private static final String RETARGET = "Retarget a Utinni Effect";

    private float attritionImmunity(VirtualTableScenario scn, String starship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard(starship));
    }

    private VirtualTableScenario starDestroyersWithNeedaPiloting(String starship) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("avenger"), scn.GetDSCard("devastator"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("avenger")));
        assertEquals(0, attritionImmunity(scn, "avenger"), scn.epsilon);
        scn.BoardAsPilot(scn.GetDSCard(starship), scn.GetDSCard("needa"));
        return scn;
    }

    @Test
    public void CaptainNeedaPilotingAvengerAddsTwoPowerAndMakesItImmuneToAttritionLessThanFour() {
        var scn = starDestroyersWithNeedaPiloting("avenger");
        assertEquals(10, scn.GetPower(scn.GetDSCard("avenger")));
        assertEquals(4, attritionImmunity(scn, "avenger"), scn.epsilon);
        assertEquals(8, scn.GetPower(scn.GetDSCard("devastator")));
    }

    @Test
    public void CaptainNeedaPilotingAnotherStarshipAddsTwoPowerButNoImmunity() {
        var scn = starDestroyersWithNeedaPiloting("devastator");
        assertEquals(10, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(0, attritionImmunity(scn, "devastator"), scn.epsilon);
        assertEquals(0, attritionImmunity(scn, "avenger"), scn.epsilon);
    }

    @Test
    public void CaptainNeedaMayRetargetApplicableUtinniEffectToHimself() {
        var scn = GetScenario();
        var needa = scn.GetDSCard("needa");
        var vader = scn.GetDSCard("vader");
        var bidding = scn.GetLSCard("bidding");
        var system = scn.GetDSCard("system");
        scn.MoveCardsToLSHand(bidding);
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), needa, vader);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(bidding);
        scn.LSChooseCard(system);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(Filters.cardOnTableTargeting(vader).accepts(scn.game(), bidding));
        assertEquals(0, scn.GetBattleDestinyAbility(vader));

        scn.DSUseCardAction(needa, RETARGET);
        scn.DSChooseCard(bidding);
        scn.PassAllResponses();
        assertTrue(Filters.cardOnTableTargeting(needa).accepts(scn.game(), bidding));
        assertFalse(Filters.cardOnTableTargeting(vader).accepts(scn.game(), bidding));
        assertEquals(6, scn.GetBattleDestinyAbility(vader));
        assertEquals(0, scn.GetBattleDestinyAbility(needa));
    }

    @Test
    public void CaptainNeedaMayNotRetargetUtinniEffectThatOnlyTargetsRebels() {
        var scn = GetScenario();
        var needa = scn.GetDSCard("needa");
        var lost = scn.GetDSCard("wilderness");
        scn.MoveCardsToDSHand(lost);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), needa);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(lost);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(needa, RETARGET));
    }

    /** Light Side has more power in a battle at Marketplace against two Stormtroopers. */
    private VirtualTableScenario battleWithNeeda(boolean needaInBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(needaInBattle ? site : scn.GetLSStartingLocation(), scn.GetDSCard("needa"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4), scn.GetLSFiller(5));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void CaptainNeedaInBattleKeepsYourOtherUnhitCharactersFromBeingForfeited() {
        var scn = battleWithNeeda(true);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.PrepareLSDestiny(6);
        scn.LSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        assertTrue(scn.GetDSFiller(1).isHit());
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("needa"), scn.GetDSFiller(1)));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSFiller(2)));
    }

    @Test
    public void CaptainNeedaElsewhereDoesNotProtectYourCharacters() {
        var scn = battleWithNeeda(false);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSFiller(1), scn.GetDSFiller(2)));
    }
}

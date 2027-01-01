package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** How Liberty Dies */
public class Card_225_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "225_47"); // How Liberty Dies
                    put("senate", "12_75"); // Galactic Senate
                    put("valorum", "12_30"); // Valorum
                    put("palpatine", "12_29"); // Senator Palpatine
                    put("amidala", "12_23"); // Queen Amidala, Ruler Of Naboo
                    put("yarua", "12_34"); // Yarua
                    put("hovercam", "14_35"); // Senate Hovercam
                    put("defer", "12_43"); // I Will Not Defer
                    put("luke", "1_19"); // Luke Skywalker
                    put("top1", "1_146"); // X-wing
                    put("top2", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HowLibertyDiesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("How Liberty Dies", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetSenate(String senator) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.AttachCardsTo(scn.GetLSCard("senate"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard(senator));
        return scn;
    }

    @Test
    public void HowLibertyDiesDeploysOnGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("senate"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("senate"), scn.GetLSCard("card")));
    }

    @Test
    public void HowLibertyDiesCancelsYourPoliticalEffects() {
        var scn = GetSenate("valorum");
        scn.MoveCardsToLSHand(scn.GetLSCard("defer"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("defer"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("defer"));
    }

    @Test
    public void HowLibertyDiesJusticeSubtractsOneFromWeaponDestinyDuringBattle() {
        var scn = GetSenate("valorum");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Justice")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Justice");
        scn.LSChooseCard(scn.GetLSCard("valorum"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void HowLibertyDiesOrderPeeksAtTopTwoCardsOfAnyReserveDeckDuringAnyMovePhaseTwicePerTurn() {
        var scn = GetSenate("valorum");
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        for (int i = 0; i < 2; i++) {
            var second = scn.GetDSCard("vader") == scn.GetTopOfDSReserveDeck() ? scn.GetDSCard("blaster") : scn.GetDSCard("vader");
            scn.LSUseCardAction(scn.GetLSCard("card"), "Order");
            scn.LSChooseCard(scn.GetLSCard("valorum"));
            var top = scn.GetTopOfDSReserveDeck();
            scn.LSChooseCard(top); //the pile
            scn.PassAllResponses();
            scn.LSChooseCard(top);
            scn.LSChooseCard(second); //the last card chosen ends on top
            scn.PassAllResponses();
            assertEquals(second, scn.GetTopOfDSReserveDeck());
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Order"));
    }

    @Test
    public void HowLibertyDiesPeaceSubtractsOneFromAttritionAgainstYou() {
        var scn = GetSenate("amidala");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Peace")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        float attrition = scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peace");
        scn.LSChooseCard(scn.GetLSCard("amidala"));
        scn.PassAllResponses();
        assertEquals(attrition - 1, scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS), scn.epsilon);
    }

    private VirtualTableScenario GetTaxation(String choice) {
        var scn = GetSenate("yarua");
        scn.MoveCardsToLSHand(scn.GetLSCard("palpatine"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), choice);
        scn.LSChooseCard(scn.GetLSCard("yarua"));
        scn.PassAllResponses();
        assertEquals(force + (choice.startsWith("Activate") ? 1 : 0), scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void HowLibertyDiesTaxationPlacesCharacterWithPoliticsInUsedPileToActivateForceOrDeploySenateHovercam() {
        var scn = GetTaxation("Activate 1 Force");
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("palpatine"));
        scn = GetTaxation("Deploy Senate Hovercam");
        scn.LSChooseCard(scn.GetLSCard("hovercam"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("palpatine"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("senate"), scn.GetLSCard("hovercam")));
    }
}

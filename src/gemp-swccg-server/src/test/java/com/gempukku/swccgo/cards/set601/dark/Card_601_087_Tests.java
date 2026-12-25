package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Hunt Down And Destroy The Jedi */
public class Card_601_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("shadow", "601_95");
                    put("galen", "601_81");
                    put("saber", "601_82");
                    put("maul", "11_54");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                HuntDown,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void HuntDownAndDestroyTheJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hunt Down And Destroy The Jedi", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup HuntDown = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "601_87");
                put("coruscant", "12_165"); // Coruscant
                put("city", "7_277"); // Coruscant: Imperial City
                put("plans", "601_73"); // A Sith's Plans
            }};
        }

        public void Setup(VirtualTableScenario scn) { DeployObjectiveCards(scn); }
    };

    /** Takes the first choice offered until every card that the Objective deploys is on the table. */
    private static void DeployObjectiveCards(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.DSAnyDecisionsAvailable(); i++) {
            var parameters = scn.GetAwaitingDecisionParams(VirtualTableScenario.DS);
            if (scn.DSDecisionAvailable("Activate action"))
                return;
            if (scn.DSDecisionAvailable("On which side"))
                scn.DSChoose("Left");
            else if (parameters.containsKey("cardId") && !parameters.containsKey("selectable"))
                scn.DSDecided(parameters.get("cardId")[0]);
            else if (parameters.containsKey("selectable") && scn.DSGetSelectableCount() > 0)
                scn.DSDecided(parameters.get("cardId")[java.util.Arrays.asList(parameters.get("selectable")).indexOf("true")]);
            else
                return;
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediDeploysCoruscantImperialCityAndASithsPlans() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("coruscant"), scn.GetDSCard("city"));
        assertInZone(Zone.ATTACHED, scn.GetDSCard("plans"));
        assertFalse(scn.GetDSCard("card").isFlipped());
    }

    @Test
    public void HuntDownAndDestroyTheJediTakesRogueShadowIntoHandFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("shadow"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("shadow"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Rogue Shadow");
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("shadow")))
            scn.DSChooseCard(scn.GetDSCard("shadow"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("shadow"));
    }

    @Test
    public void HuntDownAndDestroyTheJediForbidsEpisodeIDarkJediForRemainderOfGameOnBothSides() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"));
        scn.EnsureDSForcePile(10);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("card").isFlipped());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void HuntDownAndDestroyTheJediFlipsWhenGalenOrVaderAtBattlegroundSiteUnlessOpponentHasUniqueCharacterOfAbilityOverThree() {
        for (String character : new String[]{"galen", "vader"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("obi"), scn.GetLSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            assertFalse(scn.GetDSCard("card").isFlipped());
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("obi"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.GetDSCard("card").isFlipped());
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediAddsTwoToGalensImmunityForEachJediPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"), scn.GetLSCard("obi"), scn.GetLSCard("trooper"));
        assertEquals(4 + 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("galen")), scn.epsilon);
    }

    /** Galen fires his lightsaber at a Rebel Trooper with this destiny drawn twice; the trooper is then forfeited. Must Light Side lose 2 Force? */
    private boolean LosesTwoForce(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("galen"), scn.GetDSCard("vader"), scn.GetLSCard("obi"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("galen"), scn.GetDSCard("saber"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(destiny > 0, scn.GetLSCard("trooper").isHit());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("esponses"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.LSDecisionAvailable("Choose Force to lose") && !scn.LSDecisionAvailable("or a card from battle");
    }

    @Test
    public void HuntDownAndDestroyTheJediOpponentLosesTwoForceWhenCharacterHitByGalensLightsaberLeavesTable() {
        assertTrue(LosesTwoForce(4));
        assertFalse(LosesTwoForce(0));
    }
}

package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Twi'lek Advisor (V) (Legacy Block 3, 1230_51 / 601_121): the Virtual Block 3 sheet text, the latest version. */
public class Card_601_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("advisor", "601_121");
                    put("boba", "5_91");
                    put("trooper", "1_194");
                    put("rodian", "2_104");
                    put("dengar", "4_100");
                    put("den", "6_143");
                    put("resistance", "6_147");
                    put("guarded", "6_150");
                    put("reflexes", "6_146");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.DeclineDSStartingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TwilekAdvisorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("advisor").getBlueprint();
        
        assertEquals("Twi'lek Advisor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TwilekAdvisorVHasTheLatestText() {
        var card = GetScenario().GetDSCard("advisor").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertNull(card.getLegacyVersion());
        assertEquals("USED: Use 3 Force to deploy a unique (•) alien (for free) from hand or Used Pile; reshuffle. STARTING: Take into hand and/or deploy from Reserve Deck up to three Effects of any kind with 'Jabba' in lore or game text; reshuffle. Place this Interrupt in Reserve Deck.", card.getGameText());
    }

    @Test
    public void TwilekAdvisorVUses3ForceToDeployAUniqueAlienFromHandForFree() {
        //test1: only the unique alien may be chosen, not a restricted alien or an Imperial
        //test2: 3 Force used in all
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        var boba = scn.GetDSCard("boba");

        scn.StartGame();
        scn.MoveCardsToDSHand(advisor, boba, scn.GetDSCard("dengar"), scn.GetDSCard("trooper"), scn.GetDSCard("rodian"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(advisor, "from hand");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(boba, scn.GetDSCard("dengar"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("rodian"))); //test1
        scn.DSChooseCard(boba);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), boba);
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, advisor);
    }

    @Test
    public void TwilekAdvisorVUses3ForceToDeployAUniqueAlienFromUsedPileForFree() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        var boba = scn.GetDSCard("boba");

        scn.StartGame();
        scn.MoveCardsToDSHand(advisor);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(boba, scn.GetDSCard("rodian"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(advisor, "from Used Pile");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(boba);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), boba);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void TwilekAdvisorVMayNotDeployAnAlienWithLessThan3Force() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        scn.StartGame();
        scn.MoveCardsToDSHand(advisor, scn.GetDSCard("boba"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(advisor));
    }

    private VirtualTableScenario GetStartScenario(Consumer<VirtualTableScenario> steps) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("advisor", "601_121");
                    put("den", "6_143");
                    put("resistance", "6_147");
                    put("guarded", "6_150");
                    put("reflexes", "6_146");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>();
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        steps.accept(scn);
                    }
                },
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TwilekAdvisorVStartingTakesOrDeploysUpToThreeEffectsWithJabbaInLoreOrGameText() {
        //test1: an Effect without 'Jabba' may not be chosen
        //test2: Effects deployed, or kept in hand when deploying is declined
        //test3: this Interrupt goes to Reserve Deck
        var scn = GetStartScenario(s -> {
            s.DSChooseCard(s.GetDSCard("advisor"));
            s.PassAllResponses();
            assertEquals(3, s.DSGetSelectableCount()); //test1
            assertFalse(s.DSHasCardChoiceAvailable(s.GetDSCard("reflexes"))); //test1
            s.DSChooseCard(s.GetDSCard("den"));
            s.PassAllResponses();
            s.DSChooseYes();
            s.PassAllResponses();
            s.DSChooseCard(s.GetDSCard("resistance"));
            s.PassAllResponses();
            s.DSChooseNo();
            s.PassAllResponses();
            s.DSChooseCard(s.GetDSCard("guarded"));
            s.PassAllResponses();
            s.DSChooseYes();
            s.PassAllResponses();
        });
        scn.StartGame(false);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("den"), scn.GetDSCard("guarded")); //test2
        assertInHand(scn.GetDSCard("resistance")); //test2
        assertNotEquals(Zone.LOST_PILE, scn.GetDSCard("advisor").getZone()); //test3
        assertEquals(0, scn.GetDSLostPileCount() + scn.GetDSUsedPileCount()); //test3
    }

    @Test
    public void TwilekAdvisorVStartingMayStopAfterOneEffect() {
        var scn = GetStartScenario(s -> {
            s.DSChooseCard(s.GetDSCard("advisor"));
            s.PassAllResponses();
            s.DSChooseCard(s.GetDSCard("den"));
            s.PassAllResponses();
            s.DSChooseYes();
            s.PassAllResponses();
            s.DSPass();
            s.PassAllResponses();
            s.DSPass();
            s.PassAllResponses();
        });
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("den"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("resistance").getZone());
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("guarded").getZone());
    }
}

package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jerus", "14_14");
                    put("amidala", "14_25");
                    put("panaka", "12_2");
                    put("leia", "102_3");
                    put("officer", "14_30");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("precision", "4_129");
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
    public void JerusJannickStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jerus").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.JERUS);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Deploys Jerus to the site and returns the Force used. */
    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site) {
        var jerus = scn.GetLSCard("jerus");
        scn.MoveCardsToLSHand(jerus);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(jerus, site);
        assertAtLocation(site, jerus);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void JerusJannickDeploysForTwoLessToSameSiteAsAmidala() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), amidala);
        assertEquals(1, ForceUsedToDeploy(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void JerusJannickDeploysForFullCostToAnotherSite() {
        var scn = GetScenario();
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), amidala);
        assertEquals(3, ForceUsedToDeploy(scn, scn.GetDSStartingLocation()));
    }

    /** Vader and five stormtroopers, one armed, battle Jerus and his companions. */
    private void DSBattlesJerusAnd(VirtualTableScenario scn, PhysicalCardImpl... companions) {
        var jerus = scn.GetLSCard("jerus");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, trooper, jerus, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.MoveCardsToLocation(site, companions);
        scn.AttachCardsTo(trooper, blaster);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void JerusJannickYourLeadersMayNotBeTargetedByWeaponsInBattleWithAmidala() {
        var scn = GetScenario();
        //test1: Amidala and Panaka are leaders
        //test2: Jerus and the security officer are not
        var jerus = scn.GetLSCard("jerus");
        var amidala = scn.GetLSCard("amidala");
        var panaka = scn.GetLSCard("panaka");
        var officer = scn.GetLSCard("officer");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        DSBattlesJerusAnd(scn, amidala, panaka, officer);
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoicesNotAvailable(amidala, panaka)); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(jerus, officer)); //test2
    }

    @Test
    public void JerusJannickYourLeadersMayNotBeTargetedByWeaponsInBattleWithLeia() {
        var scn = GetScenario();
        var jerus = scn.GetLSCard("jerus");
        var leia = scn.GetLSCard("leia");
        var panaka = scn.GetLSCard("panaka");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        DSBattlesJerusAnd(scn, leia, panaka, scn.GetLSCard("officer"));
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoicesNotAvailable(leia, panaka));
        assertTrue(scn.DSHasCardChoiceAvailable(jerus));
    }

    @Test
    public void JerusJannickYourLeadersMayBeTargetedInBattleWithoutAmidalaOrLeia() {
        var scn = GetScenario();
        var panaka = scn.GetLSCard("panaka");
        var blaster = scn.GetDSCard("blaster");

        scn.StartGame();
        DSBattlesJerusAnd(scn, panaka);
        scn.DSUseCardAction(blaster);
        assertTrue(scn.DSHasCardChoiceAvailable(panaka));
    }

    /** Only Dark Side draws battle destiny. */
    private void SkipToDamageWithDSDestinyOf6(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(6);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.LSChooseNo();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("damage segment") || scn.LSDecisionAvailable("forfeit"));
    }

    @Test
    public void JerusJannickMayBeForfeitedToSatisfyAllBattleDamageAndAttritionInBattleWithAmidala() {
        var scn = GetScenario();
        //test1: both battle damage and attrition are owed
        //test2: Jerus is forfeited and nothing more is owed
        var jerus = scn.GetLSCard("jerus");
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        DSBattlesJerusAnd(scn, amidala);
        SkipToDamageWithDSDestinyOf6(scn);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 3); //test1
        assertTrue(scn.GetUnpaidLSAttrition() > 3);
        scn.LSUseCardAction(jerus, "Forfeit to satisfy all battle damage and attrition");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, jerus); //test2
        assertAtLocation(scn.GetDSStartingLocation(), amidala);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void JerusJannickForfeitedNormallySatisfiesOnlyHisForfeitValue() {
        var scn = GetScenario();
        var jerus = scn.GetLSCard("jerus");
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        DSBattlesJerusAnd(scn, amidala);
        SkipToDamageWithDSDestinyOf6(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        scn.LSPass();
        scn.LSPayBattleDamageFromCardInPlay(jerus);
        assertInZone(Zone.LOST_PILE, jerus);
        assertEquals(damage - 3, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void JerusJannickMayNotSatisfyEverythingInBattleWithoutAmidalaOrLeia() {
        var scn = GetScenario();
        var jerus = scn.GetLSCard("jerus");
        var panaka = scn.GetLSCard("panaka");

        scn.StartGame();
        DSBattlesJerusAnd(scn, panaka);
        SkipToDamageWithDSDestinyOf6(scn);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        scn.LSExpectDecision("Choose Force to lose or a card from battle to forfeit");
        assertAtLocation(scn.GetDSStartingLocation(), jerus);
    }

    @Test
    public void JerusJannickSatisfiesOnlyBattleDamageIfHitWithPrecisionTargetingOnTable() {
        var scn = GetScenario();
        //test1: only battle damage is offered
        //test2: Jerus is lost, the battle damage is gone and attrition remains
        var jerus = scn.GetLSCard("jerus");
        var amidala = scn.GetLSCard("amidala");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("precision"));
        DSBattlesJerusAnd(scn, amidala);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(jerus);
        scn.PassAllResponses();
        assertTrue(jerus.isHit());
        SkipToDamageWithDSDestinyOf6(scn);
        int attrition = scn.GetUnpaidLSAttrition();
        assertTrue(attrition > 0);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertFalse(scn.LSCardActionAvailable(jerus, "and attrition")); //test1
        scn.LSUseCardAction(jerus, "Forfeit to satisfy all battle damage");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, jerus); //test2
        assertEquals(0, scn.GetUnpaidLSBattleDamage());
        assertEquals(attrition, scn.GetUnpaidLSAttrition());
    }
}

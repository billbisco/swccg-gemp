package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("momaw", "1_20");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("armor", "5_109");
                    put("trooper", "1_194");
                    put("greedo", "2_89");
                    put("vader", "1_168");
                    put("boba", "5_91");
                    put("probe", "3_90");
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
    public void MandalorianArmorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("armor").getBlueprint();

        assertEquals("Mandalorian Armor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario armorInHandWithForce(int force) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("armor"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("greedo"),
                scn.GetDSCard("vader"), scn.GetDSCard("boba"), scn.GetDSCard("probe"), scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.PassControlActions();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        return scn;
    }

    @Test
    public void MandalorianArmorDeploysOnYourAlienOrImperialExceptVaderOrBobaFettUsingThreeForce() {
        var scn = armorInHandWithForce(3);
        var armor = scn.GetDSCard("armor");
        scn.DSDeployCard(armor);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("greedo")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("vader"), scn.GetDSCard("boba"), scn.GetDSCard("probe"), scn.GetLSCard("momaw")));
        scn.DSChooseCard(scn.GetDSCard("greedo"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("greedo"), armor));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void MandalorianArmorMayNotDeployWithTwoForce() {
        var scn = armorInHandWithForce(2);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("armor")));
    }

    @Test
    public void MandalorianArmorGivesPowerPlusTwoArmorFiveAndImmunityToAttritionLessThanThree() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, scn.GetDSFiller(1));
        assertEquals(1, scn.GetPower(trooper));
        assertFalse(scn.game().getModifiersQuerying().hasArmor(scn.gameState(), trooper));

        scn.AttachCardsTo(trooper, scn.GetDSCard("armor"));
        assertEquals(3, scn.GetPower(trooper));
        assertEquals(5, scn.GetArmor(trooper));
        assertEquals(5, scn.GetDefense(trooper));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
        assertEquals(1, scn.GetPower(scn.GetDSFiller(1)));
    }

    /** The armored trooper alone defends against Luke, whose side draws the given battle destiny. */
    private boolean armoredTrooperMustAnswerAttrition(int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("armor"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(destiny);
        scn.SkipToDamageSegment(true);
        assertEquals(destiny, scn.GetLSTotalDestiny());
        while (scn.GetUnpaidDSBattleDamage() > 0) {
            scn.DSPayBattleDamageFromReserveDeck();
        }
        scn.DSExpectDecision("Choose a card from battle to forfeit");
        return !scn.DSDecisionAvailable("if desired");
    }

    @Test
    public void MandalorianArmorProtectsFromAttritionOfTwoButNotThree() {
        assertFalse(armoredTrooperMustAnswerAttrition(2));
        assertTrue(armoredTrooperMustAnswerAttrition(3));
    }
}

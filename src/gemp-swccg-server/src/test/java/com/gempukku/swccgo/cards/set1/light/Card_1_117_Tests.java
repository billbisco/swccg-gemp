package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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

/** This Is All Your Fault */
public class Card_1_117_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fault", "1_117"); // This Is All Your Fault
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tagge", "1_178"); // General Tagge
                    put("vader", "1_168"); // Darth Vader
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThisIsAllYourFaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fault").getBlueprint();

        assertEquals("This Is All Your Fault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light loses a battle to Vader (who adds 1 to destiny draws) and Tagge and has attrition to satisfy; its droid is at the given site. */
    private VirtualTableScenario GetAttritionScenario(boolean droidInBattle) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tagge"), scn.GetLSCard("leia"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(droidInBattle ? site : scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fault"));
        scn.EnsureLSForcePile(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        assertEquals(5 + 1, scn.GetUnpaidLSAttrition());
        scn.PassDamageSegmentActions();
        return scn;
    }

    @Test
    public void ThisIsAllYourFaultLosesDroidToCancelAllAttrition() {
        var scn = GetAttritionScenario(true);
        var droid = scn.GetLSCard("droid");
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 0);
        scn.LSPlayCard(scn.GetLSCard("fault"), "Lose droid");
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, droid);
        assertEquals(0, scn.GetUnpaidLSAttrition());
        // battle damage is not canceled
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
    }

    @Test
    public void ThisIsAllYourFaultNeedsDroidAtTheBattle() {
        var scn = GetAttritionScenario(false);
        // with a droid there the Interrupt is offered first
        assertTrue(scn.AwaitingLSAttritionPayment());
    }

    /** Tagge fires a blaster rifle at Leia Organa (defense value 3, forfeit 6) on Dark's turn. */
    private VirtualTableScenario GetWeaponScenario(boolean droidAtSite, int destiny) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("tagge"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLocation(droidAtSite ? site : scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fault"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void ThisIsAllYourFaultRetargetsWeaponToDroidWhichUsesForfeitOfOriginalTarget() {
        var scn = GetWeaponScenario(true, 6);
        var tagge = scn.GetLSCard("leia");
        var droid = scn.GetLSCard("droid");
        assertEquals(3, scn.GetForfeit(droid));
        while (!scn.LSAnyDecisionsAvailable())
            scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("fault"), "Re-target");
        scn.LSChooseCard(tagge);
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertFalse(tagge.isHit());
        assertTrue(droid.isHit());
        assertEquals(6, scn.GetForfeit(droid));
    }

    @Test
    public void ThisIsAllYourFaultMayRetargetOnlyToDroidAtSameSite() {
        var scn = GetWeaponScenario(false, 6);
        while (!scn.LSAnyDecisionsAvailable())
            scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fault")));
    }
}

package com.gempukku.swccgo.cards.set3.dark;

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

/** Self-Destruct Mechanism */
public class Card_3_134_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("mechanism", "3_134"); // Self-Destruct Mechanism
                    put("droid", "1_193"); // R4-M9 (Arfour-Emmnine)
                    put("tagge", "1_178"); // General Tagge
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SelfDestructMechanismStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mechanism").getBlueprint();

        assertEquals("Self-Destruct Mechanism", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark loses a battle to Obi-Wan and Luke and has attrition of 5 to satisfy; its droid is at the given site. */
    private VirtualTableScenario GetAttritionScenario(boolean droidInBattle) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetLSCard("luke"), scn.GetDSCard("tagge"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(droidInBattle ? site : scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mechanism"));
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetUnpaidDSAttrition());
        scn.PassDamageSegmentActions();
        return scn;
    }

    @Test
    public void SelfDestructMechanismLosesDroidToCancelAllAttrition() {
        var scn = GetAttritionScenario(true);
        var droid = scn.GetDSCard("droid");
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 0);
        scn.DSPlayCard(scn.GetDSCard("mechanism"), "Lose droid");
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, droid);
        assertEquals(0, scn.GetUnpaidDSAttrition());
        // battle damage is not canceled
        assertEquals(damage, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void SelfDestructMechanismNeedsDroidAtTheBattle() {
        var scn = GetAttritionScenario(false);
        // with a droid there the Interrupt is offered first
        assertTrue(scn.AwaitingDSAttritionPayment());
    }

    /** Luke fires a blaster rifle at General Tagge (defense value 3, forfeit 4) on Light's turn. */
    private VirtualTableScenario GetWeaponScenario(boolean droidAtSite, int destiny) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tagge"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToLocation(droidAtSite ? site : scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mechanism"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tagge"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void SelfDestructMechanismRetargetsWeaponToDroidWhichUsesForfeitOfOriginalTarget() {
        var scn = GetWeaponScenario(true, 6);
        var tagge = scn.GetDSCard("tagge");
        var droid = scn.GetDSCard("droid");
        assertEquals(3, scn.GetForfeit(droid));
        while (!scn.DSAnyDecisionsAvailable())
            scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("mechanism"), "Re-target");
        scn.DSChooseCard(tagge);
        scn.DSChooseCard(droid);
        scn.PassAllResponses();
        assertFalse(tagge.isHit());
        assertTrue(droid.isHit());
        assertEquals(4, scn.GetForfeit(droid));
    }

    @Test
    public void SelfDestructMechanismMayRetargetOnlyToDroidAtSameSite() {
        var scn = GetWeaponScenario(false, 6);
        while (!scn.DSAnyDecisionsAvailable())
            scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("mechanism")));
    }
}

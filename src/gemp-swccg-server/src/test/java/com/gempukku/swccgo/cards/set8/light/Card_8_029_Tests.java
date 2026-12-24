package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sergeant Junkin */
public class Card_8_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_29"); // Sergeant Junkin
                    put("bunker", "8_70"); // Endor: Bunker
                    put("door", "8_69"); // Endor: Back Door
                    put("event", "8_43"); // Deactivate The Shield Generator
                    put("mine", "8_90"); // Explosive Charge
                    put("mine2", "8_90"); // Explosive Charge
                    put("grenade", "3_73"); // Concussion Grenade
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantJunkinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sergeant Junkin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Luke attempts to blow away Bunker with these two draws and this many Explosive Charges, and Junkin at Bunker or at Back Door. */
    private boolean IsBunkerBlownAway(boolean junkinAtBunker, int firstDestiny, int secondDestiny, int charges) {
        var scn = GetScenario();
        var bunker = scn.GetLSCard("bunker");
        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(junkinAtBunker ? bunker : scn.GetLSCard("door"), scn.GetLSCard("card"));
        scn.AttachCardsTo(bunker, scn.GetLSCard("event"), scn.GetLSCard("mine"));
        if (charges == 2)
            scn.AttachCardsTo(bunker, scn.GetLSCard("mine2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(secondDestiny);
        scn.PrepareLSDestiny(firstDestiny);
        scn.LSUseCardAction(scn.GetLSCard("event"));
        scn.PassAllResponses();
        return !scn.AwaitingLSControlPhaseActions() && !scn.AwaitingDSControlPhaseActions();
    }

    @Test
    public void SergeantJunkinAddsOneToDeactivateTheShieldGeneratorTotalForEachExplosiveCharge() {
        assertTrue(IsBunkerBlownAway(true, 6, 3, 1)); // 9 + 3 + 1 > 12
        assertFalse(IsBunkerBlownAway(true, 6, 2, 1)); // 8 + 3 + 1 = 12
        assertTrue(IsBunkerBlownAway(true, 3, 2, 2)); // 5 + 6 + 2 > 12
        assertFalse(IsBunkerBlownAway(true, 3, 1, 2)); // 4 + 6 + 2 = 12
    }

    @Test
    public void SergeantJunkinAddsNothingToDeactivateTheShieldGeneratorWhenNotAtBunker() {
        assertFalse(IsBunkerBlownAway(false, 6, 3, 1)); // 9 + 3 = 12
    }

    /** This Rebel throws a Concussion Grenade at a site with Han (destiny 1), Leia (destiny 1) and Vader (destiny 1). */
    private VirtualTableScenario ThrowGrenade(String thrower, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(thrower), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("vader"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard(thrower), scn.GetLSCard("grenade"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("grenade"));
        scn.LSChooseCard(site);
        return scn;
    }

    @Test
    public void SergeantJunkinMakesYourCharactersImmuneToHisConcussionGrenade() {
        var scn = ThrowGrenade("card", 1);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("vader")); // the order of the losses
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"), scn.GetDSFiller(1));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
    }

    @Test
    public void SergeantJunkinDoesNotProtectFromAnotherRebelsConcussionGrenade() {
        var scn = ThrowGrenade("luke", 1);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("vader")));
    }

    private VirtualTableScenario ThrowGrenadeAndUse(String option, int destiny) {
        var scn = ThrowGrenade("card", destiny);
        for (int i = 0; i < 40 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), option)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), option);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SergeantJunkinMayAddOrSubtractOneFromHisGrenadesWeaponDestiny() {
        var plus = ThrowGrenadeAndUse("Add 1 to weapon destiny", 0); // 0 + 1 = Vader's destiny number

        assertTrue(plus.LSHasCardChoiceAvailable(plus.GetDSCard("vader")));
        var minus = ThrowGrenadeAndUse("Subtract 1 from weapon destiny", 2); // 2 - 1 = Vader's destiny number
        assertTrue(minus.LSHasCardChoiceAvailable(minus.GetDSCard("vader")));
    }
}

package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

/** An Entire Legion Of My Best Troops */
public class Card_8_116_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("card", "8_116"); // An Entire Legion Of My Best Troops
                    put("rifle", "1_312"); // Blaster Rifle
                    put("belt", "1_207"); // Stormtrooper Utility Belt
                    put("scope", "1_199"); // Blaster Scope
                    put("blaster", "1_317"); // Imperial Blaster
                    put("trooper", "1_194"); // Stormtrooper
                    put("biker", "8_92"); // Biker Scout Trooper
                    put("vader", "1_168"); // Darth Vader
                    put("blaster2", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("An Entire Legion Of My Best Troops", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetTableScenario(boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("biker"), scn.GetDSCard("vader"));
        return scn;
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsDeploysOnYourSideOfTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsGivesStormtroopersExceptBikerScoutsArmorFour() {
        var scn = GetTableScenario(true);
        assertEquals(4, scn.GetArmor(scn.GetDSCard("trooper")));
        assertEquals(0, scn.GetArmor(scn.GetDSCard("biker")));
        assertEquals(0, scn.GetArmor(scn.GetDSCard("vader")));
    }

    /** The Force used to deploy this card on Vader. */
    private int GetForceUsed(String card, boolean withEffect) {
        var scn = GetTableScenario(withEffect);
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard(card)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsYourBlasterRiflesAndBeltsDeployMinusOne() {
        assertEquals(2, GetForceUsed("rifle", false));
        assertEquals(2 - 1, GetForceUsed("rifle", true));
        assertEquals(1, GetForceUsed("belt", false));
        assertEquals(1 - 1, GetForceUsed("belt", true));
        assertEquals(1, GetForceUsed("blaster", true));
    }

    /** Your total battle destiny when Vader (who adds 1 to each draw) draws this card. */
    private int GetBattleDestinyWith(String card) {
        var scn = GetTableScenario(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsAddsTwoToDestinyOfTheseCardsDrawnForBattleDestiny() {
        assertEquals(3 + 2 + 1, GetBattleDestinyWith("rifle"));
        assertEquals(4 + 2 + 1, GetBattleDestinyWith("belt"));
        assertEquals(4 + 2 + 1, GetBattleDestinyWith("scope"));
        assertEquals(3 + 1, GetBattleDestinyWith("blaster"));
    }

    /** Vader fires an Imperial Blaster at Han (defense value 3), drawing this card. */
    private boolean IsHanHitBy(String destinyCard) {
        var scn = GetTableScenario(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(destinyCard));
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        return scn.GetLSCard("han").isHit();
    }

    @Test
    public void AnEntireLegionOfMyBestTroopsAddsTwoToDestinyOfTheseCardsDrawnForWeaponDestiny() {
        assertTrue(IsHanHitBy("rifle")); // 3 + 2 > 3
        assertFalse(IsHanHitBy("blaster2")); // 3 = 3
    }
}

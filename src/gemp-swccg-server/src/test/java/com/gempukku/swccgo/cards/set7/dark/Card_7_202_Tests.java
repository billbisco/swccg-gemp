package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Sergeant Major Bursk */
public class Card_7_202_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "7_202"); // Sergeant Major Bursk
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                    put("northRidge", "3_149"); // Hoth: North Ridge (4th Marker)
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("trooper", "1_194"); // Stormtrooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_148"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantMajorBurskStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sergeant Major Bursk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SNOWTROOPER);
        }});
    }

    /** Bursk and Tarkin battle Luke at Ice Plains or Marketplace. */
    private VirtualTableScenario GetBattleScenario(boolean onHoth) {
        var scn = GetScenario();
        var site = onHoth ? scn.GetDSStartingLocation() : scn.GetDSCard("marketplace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    private float GetImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card"));
    }

    @Test
    public void SergeantMajorBurskIsImmuneToAttritionLessThanThreeOnlyInABattleOnHoth() {
        assertEquals(3, GetImmunity(GetBattleScenario(true)), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity(GetBattleScenario(false)), VirtualTableScenario.epsilon);
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(0, GetImmunity(scn), VirtualTableScenario.epsilon);
    }

    /** Attrition against Light Side after Dark Side draws a 4 for battle destiny. */
    private int GetAttritionAgainstOpponent(boolean onHoth) {
        var scn = GetBattleScenario(onHoth);
        scn.PrepareDSDestiny(4);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void SergeantMajorBurskAddsTwoToAttritionAgainstOpponentOnlyInABattleOnHoth() {
        assertEquals(4 + 2, GetAttritionAgainstOpponent(true));
        assertEquals(4, GetAttritionAgainstOpponent(false));
    }

    @Test
    public void SergeantMajorBurskIsPowerMinusOneWhenNotOnHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("card"));
        assertEquals(3 - 1, scn.GetPower(scn.GetDSCard("card")));
    }

    /** The Force used to deploy this card to Ice Plains or North Ridge with Bursk at Ice Plains, or not on table. */
    private int GetForceUsed(String deployed, boolean sameSite, boolean burskOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("northRidge"));
        if (burskOnTable)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(deployed));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(deployed), sameSite ? scn.GetDSStartingLocation() : scn.GetDSCard("northRidge"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SergeantMajorBurskYourSnowtroopersAreDeployMinusOneToSameHothSite() {
        assertEquals(2 - 1, GetForceUsed("snowtrooper", true, true));
        assertEquals(2, GetForceUsed("snowtrooper", true, false));
        assertEquals(2, GetForceUsed("snowtrooper", false, true));
        assertEquals(1, GetForceUsed("trooper", true, true));
    }
}

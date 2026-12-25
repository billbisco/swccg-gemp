package com.gempukku.swccgo.cards.set13.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_13_087_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153");
                    put("field", "3_62");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("garrison", "13_87");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void StormtrooperGarrisonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("garrison").getBlueprint();

        assertEquals("Stormtrooper Garrison", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.MAINTENANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
        }});
    }

    @Test
    public void StormtrooperGarrisonKeepsImperialLeadersPresentFromBeingTargetedByWeapons() {
        var scn = GetScenario();
        var garrison = scn.GetDSCard("garrison");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, garrison, tarkin, trooper, luke);
        scn.AttachCardsTo(luke, rifle);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(rifle, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(garrison, trooper));
        assertTrue(scn.LSHasCardChoiceNotAvailable(tarkin));
    }

    private int battleDestinyWith(VirtualTableScenario scn, String companion) {
        var garrison = scn.GetDSCard("garrison");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, garrison, scn.GetDSCard(companion), luke);
        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void StormtrooperGarrisonAddsOneBattleDestinyOnlyWithAnImperialLeader() {
        var scn = GetScenario();
        //total ability of 4 or more already draws one
        assertEquals(1 + 1, battleDestinyWith(scn, "tarkin"));
        assertEquals(1, battleDestinyWith(GetScenario(), "vader"));
    }

    private int forceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl drainer) {
        scn.MoveCardsToLocation(site, drainer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        return scn.GetForceDrainRemaining();
    }

    @Test
    public void StormtrooperGarrisonAddsOneToForceDrainAtOpponentsSite() {
        var scn = GetScenario();
        var garrison = scn.GetDSCard("garrison");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        assertEquals(farm.getBlueprint().getIconCount(Icon.LIGHT_FORCE) + 1, forceDrainAt(scn, farm, garrison));
    }

    @Test
    public void StormtrooperGarrisonAddsTwoToForceDrainAtOpponentsRebelBaseSite() {
        var scn = GetScenario();
        var garrison = scn.GetDSCard("garrison");
        var field = scn.GetLSCard("field");

        scn.StartGame();
        scn.MoveLocationToTable(field);
        assertEquals(field.getBlueprint().getIconCount(Icon.LIGHT_FORCE) + 2, forceDrainAt(scn, field, garrison));
    }

    @Test
    public void StormtrooperGarrisonAddsNothingToForceDrainAtYourOwnSite() {
        var scn = GetScenario();
        var garrison = scn.GetDSCard("garrison");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        assertEquals(site.getBlueprint().getIconCount(Icon.LIGHT_FORCE), forceDrainAt(scn, site, garrison));
    }

    @Test
    public void StormtrooperGarrisonIsMaintainedForOneForce() {
        var scn = GetScenario();
        var garrison = scn.GetDSCard("garrison");

        scn.StartGame();
        scn.SkipToDSTurn(Phase.DRAW);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), garrison);
        scn.PassDrawActions();
        int force = scn.GetDSForcePileCount();
        scn.DSChoose("to maintain");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), garrison);
    }
}

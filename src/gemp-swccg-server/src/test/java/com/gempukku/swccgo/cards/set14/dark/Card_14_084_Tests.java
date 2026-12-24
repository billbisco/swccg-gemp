package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("mace", "12_13");
                    put("luke", "1_19");
                    put("moseisley", "1_133");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("owo", "14_84");
                    put("infantry", "14_80");
                    put("vader", "1_168");
                    put("r4m9", "1_193");
                    put("dsmoseisley", "1_295");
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
    public void OWO1WithBackupStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("owo").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.DROID);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void OWO1WithBackupRequiresTwoMoreForceToUseLandspeed() {
        var scn = GetScenario();
        //test1: not with 2 Force
        //test2: 1 + 2 Force
        var moseisley = scn.GetLSCard("moseisley");
        var owo = scn.GetDSCard("owo");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(site, owo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(owo)); //test1
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(owo, moseisley);
        scn.PassAllResponses();
        assertAtLocation(moseisley, owo);
        assertEquals(0, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void OWO1WithBackupIsPowerPlusOneForEachOfOpponentsJediPresent() {
        var scn = GetScenario();
        //test1: a Rebel who is no Jedi, and a Jedi elsewhere, do not count
        //test2: +1 for each Jedi present
        var quigon = scn.GetLSCard("quigon");
        var mace = scn.GetLSCard("mace");
        var luke = scn.GetLSCard("luke");
        var owo = scn.GetDSCard("owo");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, owo, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quigon);
        assertEquals(6, scn.GetPower(owo)); //test1
        scn.MoveCardsToLocation(site, mace);
        assertEquals(6 + 1, scn.GetPower(owo)); //test2
        scn.MoveCardsToLocation(site, quigon);
        assertEquals(6 + 2, scn.GetPower(owo));
    }

    @Test
    public void OWO1WithBackupDrawsTwoBattleDestinyWhileWithBattleDroidAtASite() {
        var scn = GetScenario();
        //test1: two droids have no ability to draw battle destiny otherwise
        var luke = scn.GetLSCard("luke");
        var owo = scn.GetDSCard("owo");
        var infantry = scn.GetDSCard("infantry");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, owo, infantry, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void OWO1WithBackupDrawsNoBattleDestinyWithoutBattleDroid() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var owo = scn.GetDSCard("owo");
        var r4m9 = scn.GetDSCard("r4m9");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, owo, r4m9, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void OWO1WithBackupDoesNotAddItsTwoBattleDestinyToTheOneDrawnOtherwise() {
        var scn = GetScenario();
        //test1: Vader could draw one, so the total is two, not three
        var luke = scn.GetLSCard("luke");
        var owo = scn.GetDSCard("owo");
        var infantry = scn.GetDSCard("infantry");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, owo, infantry, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void OWO1WithBackupReducesOpponentsForceDrainsAtAdjacentSites() {
        var scn = GetScenario();
        //opponent's Force drain of 2 at the adjacent site becomes 1
        var trooper = scn.GetLSCard("trooper");
        var owo = scn.GetDSCard("owo");
        var dsmoseisley = scn.GetDSCard("dsmoseisley");
        scn.StartGame();
        scn.MoveLocationToTable(dsmoseisley);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), owo);
        scn.MoveCardsToLocation(dsmoseisley, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsmoseisley);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void OWO1WithBackupDoesNotReduceForceDrainsAtSitesThatAreNotAdjacent() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var owo = scn.GetDSCard("owo");
        var dsmoseisley = scn.GetDSCard("dsmoseisley");
        scn.StartGame();
        scn.MoveLocationToTable(dsmoseisley);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), owo);
        scn.MoveCardsToLocation(dsmoseisley, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsmoseisley);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void OWO1WithBackupDoesNotReduceYourOwnForceDrains() {
        var scn = GetScenario();
        var moseisley = scn.GetLSCard("moseisley");
        var owo = scn.GetDSCard("owo");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), owo);
        scn.MoveCardsToLocation(moseisley, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(moseisley);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2, scn.GetForceDrainTotal());
    }
}

package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_207_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("merc", "7_207");
                    put("merc2", "7_207");
                    put("swoop", "7_314");
                    put("landspeeder", "1_310");
                    put("black3", "1_300");
                    put("dantooine", "1_282");
                    put("stormtrooper", "1_194");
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
    public void SwoopMercenaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("merc").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    @Test
    public void SwoopMercenaryAddsTwoToPowerOfAnythingHePilotsOrDrives() {
        var scn = GetScenario();
        //test1: a vehicle he drives
        //test2: a starship he pilots
        var merc = scn.GetDSCard("merc");
        var landspeeder = scn.GetDSCard("landspeeder");
        var black3 = scn.GetDSCard("black3");
        var dantooine = scn.GetDSCard("dantooine");
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), landspeeder);
        scn.MoveCardsToLocation(dantooine, black3);
        scn.BoardAsPilot(landspeeder, merc);
        assertEquals(2 + 2, scn.GetPower(landspeeder)); //test1
        scn.MoveCardsToDSHand(merc);
        scn.BoardAsPilot(black3, merc);
        assertEquals(1 + 2, scn.GetPower(black3)); //test2
    }

    @Test
    public void SwoopMercenaryAddsThreeToLandspeedOnlyWhenDrivingASwoop() {
        var scn = GetScenario();
        //test1: the swoop's landspeed is its driver's ability of 1
        //test2: nothing for a landspeeder
        var merc = scn.GetDSCard("merc");
        var swoop = scn.GetDSCard("swoop");
        var landspeeder = scn.GetDSCard("landspeeder");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), swoop, landspeeder);
        scn.BoardAsPilot(swoop, merc);
        assertEquals(1 + 3, scn.GetLandspeed(swoop)); //test1
        scn.MoveCardsToDSHand(merc);
        scn.BoardAsPilot(landspeeder, merc);
        assertEquals(3, scn.GetLandspeed(landspeeder)); //test2
    }

    private int DSBattleDestiniesAgainstLuke(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLocation(site, cards);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void SwoopMercenaryDrawsOneBattleDestinyWhenPresentAtASiteWithAnotherSwoopMercenary() {
        var scn = GetScenario();
        var merc = scn.GetDSCard("merc");
        var merc2 = scn.GetDSCard("merc2");
        scn.StartGame();
        assertEquals(1, DSBattleDestiniesAgainstLuke(scn, merc, merc2));
    }

    @Test
    public void SwoopMercenaryDrawsNoBattleDestinyWithAnotherCharacterOfAbilityOne() {
        var scn = GetScenario();
        var merc = scn.GetDSCard("merc");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        assertEquals(0, DSBattleDestiniesAgainstLuke(scn, merc, stormtrooper));
    }

    @Test
    public void SwoopMercenaryDoesNotAddBattleDestinyWhenOneCanBeDrawnOtherwise() {
        var scn = GetScenario();
        var merc = scn.GetDSCard("merc");
        var merc2 = scn.GetDSCard("merc2");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        assertEquals(1, DSBattleDestiniesAgainstLuke(scn, merc, merc2, vader));
    }

    @Test
    public void SwoopMercenaryMustBePresentToDrawBattleDestiny() {
        var scn = GetScenario();
        //test1: driving an enclosed landspeeder he is not present
        var merc = scn.GetDSCard("merc");
        var merc2 = scn.GetDSCard("merc2");
        var landspeeder = scn.GetDSCard("landspeeder");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), landspeeder);
        scn.BoardAsPilot(landspeeder, merc);
        assertEquals(0, DSBattleDestiniesAgainstLuke(scn, merc2)); //test1
    }
}

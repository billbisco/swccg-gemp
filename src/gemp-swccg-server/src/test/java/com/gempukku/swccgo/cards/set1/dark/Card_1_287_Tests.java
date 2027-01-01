package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_287_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("ywing", "1_147");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("room", "1_287");
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
                    put("kessel", "1_288");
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
    public void DeathStarWarRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("room").getBlueprint();

        assertEquals("Death Star: War Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("If you initiate a battle here, add one battle destiny.", card.getLocationLightSideGameText());
        assertEquals("If you control, with a leader here, all Rebel Troopers and Y-wings on table are forfeit -1.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(0, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void DeathStarWarRoomMakesRebelTroopersAndYwingsForfeitMinusOneWhileDarkSideControlsWithALeader() {
        var scn = GetScenario();
        var room = scn.GetDSCard("room");
        var tarkin = scn.GetDSCard("tarkin");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var kessel = scn.GetDSCard("kessel");
        var trooper = scn.GetLSCard("trooper");
        var ywing = scn.GetLSCard("ywing");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, ywing, xwing);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper, luke);
        //test1: controlled without a leader
        scn.MoveCardsToLocation(room, stormtrooper);
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon); //test1
        assertEquals(2, Forfeit(scn, ywing), scn.epsilon); //test1

        //test2: with a leader
        scn.MoveCardsToLocation(room, tarkin);
        assertEquals(1, Forfeit(scn, trooper), scn.epsilon); //test2
        assertEquals(1, Forfeit(scn, ywing), scn.epsilon); //test2
        assertEquals(4, Forfeit(scn, xwing), scn.epsilon); //test2
    }

    private int lightSideBattleDestiny(VirtualTableScenario scn, String initiator) {
        var room = scn.GetDSCard("room");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, luke, stormtrooper);
        scn.LSActivateForceCheat(1);
        scn.DSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(initiator, room);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void DeathStarWarRoomAddsBattleDestinyOnlyWhenLightSideInitiatesHere() {
        var scn = GetScenario();
        assertEquals(2, lightSideBattleDestiny(scn, VirtualTableScenario.LS));
        assertEquals(1, lightSideBattleDestiny(GetScenario(), VirtualTableScenario.DS));
    }
}

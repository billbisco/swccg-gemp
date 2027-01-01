package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_204_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "204_11");
                    put("rey", "204_9");
                    put("red6", "2_72");
                    put("falcon", "206_8");
                    put("beru", "1_72");
                    put("trooper", "1_28");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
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
    public void SoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solo").getBlueprint();

        assertEquals("Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.ALIEN);
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.ALIEN);
            add(Icon.RESISTANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void SoloAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var red6 = scn.GetLSCard("red6");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red6);
        scn.BoardAsPilot(red6, solo);
        assertEquals(6, scn.GetPower(red6));
    }

    private int DeployCost(boolean aboardFalcon) {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var falcon = scn.GetLSCard("falcon");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, falcon);
        scn.MoveCardsToLSHand(solo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(solo);
        scn.LSChooseCard(aboardFalcon ? falcon : site);
        if (aboardFalcon) scn.LSChoose("Pilot");
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SoloDeploysForOneLessToFalcon() {
        assertEquals(4, DeployCost(false));
        assertEquals(3, DeployCost(true));
    }

    private int BattleDestinyBeside(String companion) {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, solo, stormtrooper);
        if (companion != null) scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void SoloDrawsBattleDestinyIfUnableToOtherwiseAndAddsOneWithRey() {
        assertEquals(1, BattleDestinyBeside(null));
        assertEquals(1, BattleDestinyBeside("trooper"));
        assertEquals(2, BattleDestinyBeside("rey"));
    }

    @Test
    public void SoloPlaysInterruptFromLostPileOncePerGameThenPlacesItOutOfPlay() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var beru = scn.GetLSCard("beru");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, solo);
        scn.MoveCardsToTopOfLSLostPile(beru);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(solo, "Play an Interrupt from Lost Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(beru);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, beru);
    }
}

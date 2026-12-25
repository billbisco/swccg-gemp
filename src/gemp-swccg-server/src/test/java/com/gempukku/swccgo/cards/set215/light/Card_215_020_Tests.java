package com.gempukku.swccgo.cards.set215.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "215_20");
                    put("cell", "601_129");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                    put("red6", "2_72");
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("assault", "5_159");
                    put("ponda", "1_190");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void Tk422StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("han").getBlueprint();

        assertEquals("TK-422", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.SMUGGLER);
            add(Keyword.STORMTROOPER);
        }});
    }

    @Test
    public void Tk422DeploysOnlyIfCell2187OnTable() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var cell = scn.GetLSCard("cell");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(han);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(han));
        scn.MoveCardsToLSSideOfTable(cell);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(han);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, han);
    }

    @Test
    public void Tk422AddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var red6 = scn.GetLSCard("red6");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red6);
        scn.BoardAsPilot(red6, han);
        assertEquals(6, scn.GetPower(red6));
    }

    private int BattleDestiny(boolean armed, String opponent) {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, scn.GetDSCard(opponent));
        if (armed) scn.AttachCardsTo(han, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void Tk422AddsBattleDestinyWithStormtrooperOrBlaster() {
        assertEquals(0, BattleDestiny(false, "ponda"));
        assertEquals(1, BattleDestiny(true, "ponda"));
        assertEquals(1, BattleDestiny(false, "stormtrooper"));
    }

    /** Han fires his blaster at Vader (defense value 6) with a draw of 4, beside the given Light Side character. */
    private boolean HitsVader(String companion) {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, scn.GetLSCard(companion), vader);
        scn.AttachCardsTo(han, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        return vader.isHit();
    }

    @Test
    public void Tk422HansWeaponDestinyIsPlusOneForEachTrooperHere() {
        // 5 + 1 for Han himself (a stormtrooper) is not more than 6; another trooper makes it 7
        assertFalse(HitsVader("luke"));
        assertTrue(HitsVader("trooper"));
    }

    @Test
    public void Tk422CancelsTrooperAssaultHere() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var assault = scn.GetDSCard("assault");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, han, stormtrooper);
        scn.MoveCardsToDSHand(assault);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.DSPlayCard(assault);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, assault);
        assertEquals(1, scn.GetPower(stormtrooper));
    }
}

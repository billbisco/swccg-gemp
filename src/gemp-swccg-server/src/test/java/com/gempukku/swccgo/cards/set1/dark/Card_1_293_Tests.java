package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_293_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("wastes", "1_293");
                    put("tusken", "1_196");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void TatooineJundlandWastesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wastes").getBlueprint();

        assertEquals("Tatooine: Jundland Wastes", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void TatooineJundlandWastesRequiresLightSideTotalAbilityOfSixToDrawBattleDestinyHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var wastes = scn.GetDSCard("wastes");
        var vader = scn.GetDSCard("vader");

        //test1: ability 4; test2: ability 4 + 3; test3: Vader draws 3 + 1
        scn.StartGame();
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(wastes, luke, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSStartBattleAndSkipToWeaponsSegment(wastes);
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, scn.GetLSTotalDestiny()); //test1
        assertEquals(3 + 1, scn.GetDSTotalDestiny()); //test3

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wastes"));
        scn.MoveCardsToLocation(scn.GetDSCard("wastes"), scn.GetLSCard("luke"), scn.GetLSCard("momaw"), scn.GetDSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("wastes"));
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void TatooineJundlandWastesAddsOneToForfeitOfTuskenRaidersHere() {
        var scn = GetScenario();
        var wastes = scn.GetDSCard("wastes");
        var tusken = scn.GetDSCard("tusken");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: at another site; test2: here; test3: other characters
        scn.StartGame();
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(dsSite, tusken);
        assertEquals(1, scn.GetForfeit(tusken)); //test1
        scn.MoveCardsToLocation(wastes, tusken, trooper);
        assertEquals(2, scn.GetForfeit(tusken)); //test2
        assertEquals(2, scn.GetForfeit(trooper)); //test3
    }

    @Test
    public void TatooineJundlandWastesAddsOneToDarkSidesForceDrainIfControlled() {
        var scn = GetScenario();
        var wastes = scn.GetDSCard("wastes");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(wastes, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(wastes);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void TatooineJundlandWastesDoesNotAddToLightSidesForceDrain() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var wastes = scn.GetDSCard("wastes");

        scn.StartGame();
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(wastes, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(wastes);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal());
    }
}

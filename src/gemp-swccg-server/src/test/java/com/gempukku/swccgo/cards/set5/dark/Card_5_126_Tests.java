package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_5_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cape", "5_126");
                    put("tarkin", "1_179");
                    put("warrior", "1_194");
                    put("alien", "1_182");
                    put("droid", "1_163");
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
    public void VadersCapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cape").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void VadersCapeDeploysOnYourImperialOrAlienForThreeForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var cape = scn.GetDSCard("cape");
        var warrior = scn.GetDSCard("warrior");
        var alien = scn.GetDSCard("alien");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, alien, droid, luke);
        scn.MoveCardsToDSHand(cape);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cape);
        assertTrue(scn.DSHasCardChoicesAvailable(warrior, alien));
        assertFalse(scn.DSHasCardChoiceAvailable(droid));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
        scn.DSChooseCard(warrior);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warrior, cape));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void VadersCapeCannotDeployWithTwoForce() {
        var scn = GetScenario();
        var cape = scn.GetDSCard("cape");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior);
        scn.MoveCardsToDSHand(cape);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(cape));
    }

    @Test
    public void VadersCapeMakesWearerImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var cape = scn.GetDSCard("cape");
        var warrior = scn.GetDSCard("warrior");
        var alien = scn.GetDSCard("alien");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, alien);
        scn.AttachCardsTo(warrior, cape);
        var query = scn.game().getModifiersQuerying();
        assertEquals(5, query.getImmunityToAttritionLessThan(scn.gameState(), warrior), scn.epsilon);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), alien), scn.epsilon);
    }

    /** Grand Moff Tarkin and a Jawa draw 2 and Luke draws 3 for battle destiny. */
    private void DrawBattleDestinies(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var tarkin = scn.GetDSCard("tarkin");
        var alien = scn.GetDSCard("alien");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin, alien, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
    }

    @Test
    public void VadersCapeAddsOneToEachOfYourBattleDestinyDrawsWhenInBattle() {
        var scn = GetScenario();
        var cape = scn.GetDSCard("cape");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        scn.AttachCardsTo(tarkin, cape);
        DrawBattleDestinies(scn);
        assertEquals(2 + 1, scn.GetDSTotalDestiny());
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void VadersCapeDoesNotAddToBattleDestinyWhenWearerIsNotInBattle() {
        var scn = GetScenario();
        var cape = scn.GetDSCard("cape");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), warrior);
        scn.AttachCardsTo(warrior, cape);
        DrawBattleDestinies(scn);
        assertEquals(2, scn.GetDSTotalDestiny());
    }
}

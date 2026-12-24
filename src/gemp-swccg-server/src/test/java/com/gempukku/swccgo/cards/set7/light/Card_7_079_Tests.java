package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("feeling", "7_79");
                    put("cavern", "6_82");
                }},
                new HashMap<>() {{
                    put("expand", "1_215");
                    put("trooper", "1_194");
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
    public void UhOhStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("feeling").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void UhOhCancelsExpandTheEmpirePlayedOnJabbasPalaceSite() {
        var scn = GetScenario();
        //test1: canceled automatically as it is played, without a choice for either player
        var feeling = scn.GetLSCard("feeling");
        var cavern = scn.GetLSCard("cavern");
        var expand = scn.GetDSCard("expand");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(feeling);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, trooper);
        scn.MoveCardsToDSHand(expand);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(expand);
        scn.DSChooseCard(cavern);
        scn.PassForceUseResponses();
        assertTrue(scn.GetLSAvailableActions().isEmpty()); //test1
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, expand);
    }

    @Test
    public void UhOhDoesNotCancelExpandTheEmpireWhileARebelIsAtAJabbasPalaceSite() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var cavern = scn.GetLSCard("cavern");
        var expand = scn.GetDSCard("expand");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(feeling);
        scn.MoveLocationToTable(cavern);
        scn.MoveCardsToLocation(cavern, trooper, scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(expand);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(expand);
        scn.DSChooseCard(cavern);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(cavern, expand));
    }
}

package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "225_58");
                    put("yoda", "4_2");
                    put("luke", "1_19");
                    put("jungle", "4_86");
                    put("test1", "4_77");
                }},
                new HashMap<>(),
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
    public void YodasHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hope").getBlueprint();

        assertEquals("Yoda's Hope", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_25);
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "225_58");
                    put("momaw", "1_20");
                }},
                new HashMap<>(),
                20, 20,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("objective", "225_53");
                            put("corridor", "225_40");
                            put("hut", "4_89");
                            put("yoda", "4_2");
                            put("disintegrations", "225_55");
                            put("patience", "225_57");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                            scn.PassResponses();
                        }
                    }
                },
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YodasHopeDeploysOnlyWithDagobahObjectiveOnTable() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, yoda);
        scn.MoveCardsToLSHand(hope);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSExpectDecision("eploy");
        assertFalse(scn.LSDeployAvailable(hope));
    }

    @Test
    public void YodasHopeDeploysOnlyOnYodaAndIsImmuneToAlter() {
        var scn = GetObjectiveScenario();
        var hope = scn.GetLSCard("hope");
        var yodaAtHut = scn.GetLSCard("yoda");
        var bystander = scn.GetLSCard("momaw");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), bystander);
        scn.MoveCardsToLSHand(hope);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hope);
        assertTrue(scn.LSHasCardChoiceNotAvailable(bystander));
        scn.LSChooseCard(yodaAtHut);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(yodaAtHut, hope));
        assertTrue(hope.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    private VirtualTableScenario GreatWarriorIsReady(boolean withHope) {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLSHand(scn.GetLSCard("test1"));
        scn.MoveCardsToLocation(jungle, scn.GetLSCard("yoda"), scn.GetLSCard("luke"));
        if (withHope) {
            scn.AttachCardsTo(scn.GetLSCard("yoda"), scn.GetLSCard("hope"));
        }
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("test1"));
        scn.LSChooseCard(jungle);
        scn.LSChooseCard(scn.GetLSCard("yoda"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    private boolean CompletedInOwnControlPhaseByDestinyOfSeven(boolean withHope) {
        var scn = GreatWarriorIsReady(withHope);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        return scn.GetLSCard("test1").getJediTestStatus() == JediTestStatus.COMPLETED;
    }

    @Test
    public void YodasHopeYourTrainingDestinyDrawsArePlusOne() {
        //test1: 7 + 1 (Yoda) + ability 4 is not more than 12; test2: one more is
        assertFalse(CompletedInOwnControlPhaseByDestinyOfSeven(false)); //test1
        assertTrue(CompletedInOwnControlPhaseByDestinyOfSeven(true)); //test2
    }

    @Test
    public void YodasHopeJediTestMayBeAttemptedAtStartOfOpponentsDeployPhaseDrawingTwoAndChoosingOne() {
        var scn = GreatWarriorIsReady(true);
        var test1 = scn.GetLSCard("test1");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(7);
        scn.DSPass();
        scn.LSPass();
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose 1 destiny");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSDestiny(1), scn.GetLSDestiny(7)));
        scn.LSChooseCard(scn.GetLSDestiny(7));
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, test1.getJediTestStatus());
    }
}

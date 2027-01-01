package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Slave Quarters */
public class Card_217_048_Tests {
    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("rise"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
        new HashMap<>() {{
                put("card", "217_48"); // Slave Quarters
                put("family", "217_50"); // The Force Is Strong In My Family
                put("rise", "217_51"); // The Rise Of Skywalker
                put("effect", "217_52"); // Your Thoughts Dwell On Your Mother
                put("luck", "200_40"); // For Luck
                put("speak", "200_41"); // I Must Be Allowed To Speak
            }},
        new HashMap<>(),
        30, 30,
        StartingSetup.LSStartingLocation("217_48"), StartingSetup.DSStartingLocation("7_269"),
        LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
        StartingSetup.NoLSShields, StartingSetup.NoDSShields,
        VirtualTableScenario.Open);
    }

    @Test
    public void TatooineSlaveQuartersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Slave Quarters", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SKYWALKER);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetEpicEventChoice(String choice) {
        var scn = GetScenario();
        scn.StartGame();
        for (int i = 0; i < 12 && !scn.LSChoiceAvailable(choice); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSChoose(choice);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TatooineSlaveQuartersDeploysYourThoughtsDwellOnYourMotherIfYouJustChoseMyFatherHasIt() {
        var scn = GetEpicEventChoice("My Father Has It");
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("effect")));
    }

    @Test
    public void TatooineSlaveQuartersDoesNotDeployYourThoughtsDwellOnYourMotherIfYouChoseSomethingElse() {
        var scn = GetEpicEventChoice("I Have It");
        scn.LSChooseCard(scn.GetLSCard("luck"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("speak"));
        while (!scn.AwaitingDSActivatePhaseActions())
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("effect"));
    }

    @Test
    public void TatooineSlaveQuartersDeploysOnlyAsStartingLocation() {
        var scn = GetEpicEventChoice("I Have It");
        scn.LSChooseCard(scn.GetLSCard("luck"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("speak"));
        while (!scn.AwaitingDSActivatePhaseActions())
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
}

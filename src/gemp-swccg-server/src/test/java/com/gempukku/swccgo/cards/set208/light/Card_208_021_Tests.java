package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Suppressive Fire */
public class Card_208_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_21"); // Suppressive Fire
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
    public void SuppressiveFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Suppressive Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SuppressiveFireAddsOneToTotalPowerForEachOfYourCharactersPresent() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        StartBattle(scn);
        int power = scn.GetLSTotalPower();
        scn.LSPlayCard(card, "total power");
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetLSTotalPower());
        assertInZone(Zone.TOP_OF_USED_PILE, card);
    }

    @Test
    public void SuppressiveFireOpponentMayUseOneForceToDrawFirstBattleDestiny() {
        var scn = GetScenario();


        StartBattle(scn);
        int force = MakeOpponentPay(scn);
        scn.DSChooseOption("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(1 + 1, scn.GetDSUsedPileCount()); // the Force used and the destiny drawn
    }

    @Test
    public void SuppressiveFireOpponentWhoRefusesToPayDrawsNoBattleDestiny() {
        var scn = GetScenario();


        StartBattle(scn);
        int force = MakeOpponentPay(scn);
        scn.DSChooseOption("Neither");
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSUsedPileCount()); // no destiny was drawn
    }

    @Test
    public void SuppressiveFireActivatesOneForceWhenDrawnForDestiny() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        StartBattle(scn);
        scn.MoveCardsToTopOfOwnReserveDeck(card);
        int force = scn.GetLSForcePileCount();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseYes();
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(card, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    private void StartBattle(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
    }

    private int MakeOpponentPay(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("card"), "Target weapon");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        return force;
    }
}

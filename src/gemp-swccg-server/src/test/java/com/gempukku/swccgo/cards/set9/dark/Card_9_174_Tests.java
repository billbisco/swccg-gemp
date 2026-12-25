package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_174_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("thunderflare", "9_174");
                    put("destroyer", "1_302");
                    put("battery", "1_323");
                    put("heavy", "9_180");
                    put("tatooine", "1_289");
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
    public void ThunderflareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thunderflare").getBlueprint();

        assertEquals("Thunderflare", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        }});
    }

    @Test
    public void ThunderflarePermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, thunderflare);
        assertEquals(1, scn.GetDSAbilityAtLocation(tatooine));
        assertEquals(8, scn.GetPassengerCapacity(thunderflare));
    }

    @Test
    public void ThunderflareTurbolaserBatteriesDeployFreeAboard() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");
        var destroyer = scn.GetDSCard("destroyer");
        var battery = scn.GetDSCard("battery");
        var heavy = scn.GetDSCard("heavy");
        var tatooine = scn.GetDSCard("tatooine");

        //test1: aboard Thunderflare; test2: aboard another Star Destroyer
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, thunderflare, destroyer);
        scn.MoveCardsToDSHand(battery, heavy);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(heavy);
        scn.DSChooseCard(thunderflare);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(thunderflare, heavy));
        assertEquals(force, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        scn.DSDeployCard(battery);
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    private int ForceUsedToFireFrom(String ship) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard(ship), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard(ship), scn.GetDSCard("battery"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("battery"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("xwing").isHit());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ThunderflareTurbolaserBatteriesFireFreeAboard() {
        assertEquals(0, ForceUsedToFireFrom("thunderflare"));
        assertEquals(2, ForceUsedToFireFrom("destroyer"));
    }
}

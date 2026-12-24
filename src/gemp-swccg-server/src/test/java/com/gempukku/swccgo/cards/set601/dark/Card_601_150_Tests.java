package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Coruscant: Private Platform (Docking Bay) (Legacy Block 7.3, 1273_16 / 601_150): the printed (latest) text. */
public class Card_601_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("platform", "601_150");
                    put("db94", "1_291");
                    put("yavinbay", "1_297");
                    put("trooper", "1_194");
                    put("prisoner", "211_11");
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
    public void CoruscantPrivatePlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("platform").getBlueprint();
        
        assertEquals("Coruscant: Private Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("platform"), Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("platform"), Icon.LIGHT_FORCE));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.CLOUD_CITY);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void CoruscantPrivatePlatformShowsThePrintedText() {
        var card = GetScenario().GetDSCard("platform").getBlueprint();
        assertEquals("If deployed by your [Block 7] objective, may not be separated from Palpatine's Quarters. Your docking bay transit to or from here is free.", card.getLocationDarkSideGameText());
        assertEquals("All docking bay transit from same site as Insidious Prisoner is free. Your docking bay transit from here requires 2 Force.", card.getLocationLightSideGameText());
    }

    private VirtualTableScenario BeforeTransit(String from, String prisonerAt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveLocationToTable(scn.GetDSCard("db94"));
        scn.MoveLocationToTable(scn.GetDSCard("yavinbay"));
        scn.MoveCardsToLocation(scn.GetDSCard(from), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        if (prisonerAt != null)
            scn.AttachCardsTo(scn.GetDSCard(prisonerAt), scn.GetDSCard("prisoner"));
        return scn;
    }

    private int DarkSideTransitCost(String from, String to, String prisonerAt) {
        var scn = BeforeTransit(from, prisonerAt);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard(from), "ransit");
        scn.DSChooseCard(scn.GetDSCard(to));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), scn.GetDSCard("trooper"));
        return force - scn.GetDSForcePileCount();
    }

    private int LightSideTransitCost(String from, String to, String prisonerAt) {
        var scn = BeforeTransit(from, prisonerAt);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard(from), "ransit");
        scn.LSChooseCard(scn.GetDSCard(to));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(to), scn.GetLSCard("luke"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void CoruscantPrivatePlatformDarkSideTransitToOrFromHereIsFree() {
        //test1: between two other docking bays it costs 1
        //test2: from here and to here it is free
        assertEquals(1, DarkSideTransitCost("db94", "yavinbay", null)); //test1
        assertEquals(0, DarkSideTransitCost("platform", "db94", null)); //test2
        assertEquals(0, DarkSideTransitCost("db94", "platform", null)); //test2
    }

    @Test
    public void CoruscantPrivatePlatformLightSideTransitFromHereRequires2Force() {
        //test1: from here 2
        //test2: to here only what Docking Bay 94 requires
        assertEquals(2, LightSideTransitCost("platform", "yavinbay", null)); //test1
        assertEquals(2, LightSideTransitCost("db94", "platform", null)); //test2
        assertEquals(1, LightSideTransitCost("yavinbay", "platform", null)); //test2
    }

    @Test
    public void CoruscantPrivatePlatformMakesAllTransitFromSameSiteAsInsidiousPrisonerFree() {
        //test1: Insidious Prisoner here: Light Side transit from here is free
        //test2: Insidious Prisoner at another docking bay: free from there for both players
        //test3: transit from a docking bay without it is not free
        assertEquals(0, LightSideTransitCost("platform", "db94", "platform")); //test1
        assertEquals(0, LightSideTransitCost("db94", "yavinbay", "db94")); //test2
        assertEquals(0, DarkSideTransitCost("db94", "yavinbay", "db94")); //test2
        assertEquals(1, LightSideTransitCost("yavinbay", "db94", "db94")); //test3
    }
}

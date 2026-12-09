--
-- PostgreSQL database dump
--

\restrict XQMPXqT86Z0IUbkcw0c2TiJYvYpaYvChnkRX0f4dHuL65dg3SilPaRM9ig9fB6c

-- Dumped from database version 15.19
-- Dumped by pg_dump version 15.19

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: projects; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    key character varying(10) NOT NULL,
    name character varying(255) NOT NULL,
    next_seq integer DEFAULT 1 NOT NULL,
    archive_after_hours integer DEFAULT 72 NOT NULL,
    created_by uuid,
    created_at bigint DEFAULT ((EXTRACT(epoch FROM clock_timestamp()) * (1000)::numeric))::bigint NOT NULL
);


--
-- Name: segments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.segments (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    project_id uuid NOT NULL,
    name character varying(100) NOT NULL,
    "position" integer DEFAULT 1 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: tasks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tasks (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    project_id uuid NOT NULL,
    segment_id uuid NOT NULL,
    seq integer NOT NULL,
    display_id character varying(32) NOT NULL,
    title character varying(500) NOT NULL,
    description text,
    status character varying(20) DEFAULT 'todo'::character varying NOT NULL,
    priority character varying(10) DEFAULT 'medium'::character varying NOT NULL,
    assignee_id uuid,
    created_by uuid,
    archived_at timestamp without time zone,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    username character varying(32) NOT NULL,
    email character varying(255) NOT NULL,
    name character varying(255) NOT NULL,
    password_hash character varying(255),
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Data for Name: projects; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.projects VALUES ('b62242b3-4c8d-4dea-a11b-0489a6460eca', 'K4', 'Kelompok 4 PBL', 4, 72, 'a6bce385-5d01-45ed-949e-98464f887a13', 1796616688143);


--
-- Data for Name: segments; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.segments VALUES ('57d11d95-a72d-48ed-8226-95e610dfb6ed', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', 'To Do', 1, '2026-12-07 11:11:28.034827');
INSERT INTO public.segments VALUES ('3c3c42e0-7399-4550-bd9c-472a14df7af4', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', 'In Progress', 2, '2026-12-07 11:11:28.034827');
INSERT INTO public.segments VALUES ('63fcd1b0-8f1e-4076-a140-0e5ecd9e7aca', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', 'Done', 3, '2026-12-07 11:11:28.034827');
INSERT INTO public.segments VALUES ('fafc00b9-1ff7-473f-90c8-6523535ebe16', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', 'Telur', 4, '2026-12-09 17:25:15.612826');


--
-- Data for Name: tasks; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.tasks VALUES ('134c890d-31ae-48e7-909b-27271aa902da', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', '57d11d95-a72d-48ed-8226-95e610dfb6ed', 1, 'K4-1', 'Rancangan Frontend & Backend', 'Menyusun form Java Swing dan koneksi JDBC', 'todo', 'urgent', 'a6bce385-5d01-45ed-949e-98464f887a13', 'a6bce385-5d01-45ed-949e-98464f887a13', NULL, '2026-12-07 11:11:28.034827');
INSERT INTO public.tasks VALUES ('8a2df54a-6004-49b4-9d1c-d47cf577ac3a', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', '3c3c42e0-7399-4550-bd9c-472a14df7af4', 2, 'K4-2', 'Integrasi Database PostgreSQL', 'Koneksi DBHelper dan uji CRUD', 'in_progress', 'high', 'a6bce385-5d01-45ed-949e-98464f887a13', 'a6bce385-5d01-45ed-949e-98464f887a13', NULL, '2026-12-07 11:11:28.034827');
INSERT INTO public.tasks VALUES ('bfc176bb-207c-4210-9d83-7dbae9f8c2d4', 'b62242b3-4c8d-4dea-a11b-0489a6460eca', '63fcd1b0-8f1e-4076-a140-0e5ecd9e7aca', 3, 'K4-3', 'Setup Project Maven', 'Konfigurasi pom.xml dan driver PostgreSQL', 'done', 'medium', 'a6bce385-5d01-45ed-949e-98464f887a13', 'a6bce385-5d01-45ed-949e-98464f887a13', NULL, '2026-12-07 11:11:28.034827');


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.users VALUES ('a6bce385-5d01-45ed-949e-98464f887a13', 'qwe', 'qwe@polinema.ac.id', 'User Kelompok 4', '123456', '2026-12-07 11:11:28.034827');


--
-- Name: projects projects_key_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_key_key UNIQUE (key);


--
-- Name: projects projects_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_pkey PRIMARY KEY (id);


--
-- Name: segments segments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.segments
    ADD CONSTRAINT segments_pkey PRIMARY KEY (id);


--
-- Name: segments segments_project_id_name_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.segments
    ADD CONSTRAINT segments_project_id_name_key UNIQUE (project_id, name);


--
-- Name: tasks tasks_display_id_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_display_id_key UNIQUE (display_id);


--
-- Name: tasks tasks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_pkey PRIMARY KEY (id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: users users_username_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_username_key UNIQUE (username);


--
-- Name: projects projects_created_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- Name: segments segments_project_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.segments
    ADD CONSTRAINT segments_project_id_fkey FOREIGN KEY (project_id) REFERENCES public.projects(id) ON DELETE CASCADE;


--
-- Name: tasks tasks_assignee_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_assignee_id_fkey FOREIGN KEY (assignee_id) REFERENCES public.users(id);


--
-- Name: tasks tasks_created_by_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_created_by_fkey FOREIGN KEY (created_by) REFERENCES public.users(id);


--
-- Name: tasks tasks_project_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_project_id_fkey FOREIGN KEY (project_id) REFERENCES public.projects(id) ON DELETE CASCADE;


--
-- Name: tasks tasks_segment_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_segment_id_fkey FOREIGN KEY (segment_id) REFERENCES public.segments(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict XQMPXqT86Z0IUbkcw0c2TiJYvYpaYvChnkRX0f4dHuL65dg3SilPaRM9ig9fB6c

